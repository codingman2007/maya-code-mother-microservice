package com.ai.mayaaicodeai.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.ai.mayaaicodecommon.constant.AppConstant;
import com.ai.mayaaicodecommon.constant.UserConstant;
import com.ai.mayaaicodecommon.exception.BusinessException;
import com.ai.mayaaicodecommon.exception.ErrorCode;
import com.ai.mayaaicodecommon.exception.ThrowUtils;
import com.ai.mayaaicodeai.mapper.ChatHistoryMapper;
import com.ai.mayaaicodemodel.model.dto.chathistory.ChatHistoryAdminQueryRequest;
import com.ai.mayaaicodemodel.model.dto.chathistory.ChatHistoryAppPageRequest;
import com.ai.mayaaicodemodel.model.entity.App;
import com.ai.mayaaicodemodel.model.entity.ChatHistory;
import com.ai.mayaaicodemodel.model.entity.User;
import com.ai.mayaaicodemodel.model.enums.ChatMessageTypeEnum;
import com.ai.mayaaicodemodel.model.vo.ChatHistoryAdminVO;
import com.ai.mayaaicodemodel.model.vo.ChatHistoryAppPageVO;
import com.ai.mayaaicodemodel.model.vo.ChatHistoryVO;
import com.ai.mayaaicodeai.service.AppService;
import com.ai.mayaaicodeai.service.ChatHistoryService;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.update.UpdateChain;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 对话历史 服务层实现。
 *
 * @author 小曾
 */
@Service
@Slf4j
public class ChatHistoryServiceImpl extends ServiceImpl<ChatHistoryMapper, ChatHistory> implements ChatHistoryService {

    private static final int MAX_MESSAGE_LENGTH = 50000;
    private static final int MAX_ERROR_TEXT_LENGTH = 4000;

    @Resource
    @Lazy // 避免循环依赖 使用懒加载
    private AppService appService;

    @Override
    public void saveUserMessage(Long appId, Long userId, String message) {
        ThrowUtils.throwIf(appId == null || appId <= 0, ErrorCode.PARAMS_ERROR, "应用ID错误");
        ThrowUtils.throwIf(userId == null || userId <= 0, ErrorCode.PARAMS_ERROR, "用户ID错误");
        ThrowUtils.throwIf(StrUtil.isBlank(message), ErrorCode.PARAMS_ERROR, "消息不能为空");
        ChatHistory row = ChatHistory.builder()
                .message(StrUtil.subPre(message, MAX_MESSAGE_LENGTH))
                .messageType(ChatMessageTypeEnum.USER.getValue())
                .appId(appId)
                .userId(userId)
                .build();
        boolean ok = save(row);
        if (!ok) {
            log.warn("保存用户消息失败 appId={} userId={}", appId, userId);
        }
    }

    @Override
    public void saveAiReply(Long appId, Long userId, String replyContent) {
        ThrowUtils.throwIf(appId == null || appId <= 0, ErrorCode.PARAMS_ERROR, "应用ID错误");
        ThrowUtils.throwIf(userId == null || userId <= 0, ErrorCode.PARAMS_ERROR, "用户ID错误");
        String text = replyContent == null ? "" : StrUtil.subPre(replyContent, MAX_MESSAGE_LENGTH);
        ChatHistory row = ChatHistory.builder()
                .message(text)
                .messageType(ChatMessageTypeEnum.AI.getValue())
                .appId(appId)
                .userId(userId)
                .build();
        boolean ok = save(row);
        if (!ok) {
            log.warn("保存 AI 回复失败 appId={} userId={}", appId, userId);
        }
    }

    @Override
    public void saveAiFailure(Long appId, Long userId, Throwable error) {
        ThrowUtils.throwIf(appId == null || appId <= 0, ErrorCode.PARAMS_ERROR, "应用ID错误");
        ThrowUtils.throwIf(userId == null || userId <= 0, ErrorCode.PARAMS_ERROR, "用户ID错误");
        String detail = error == null ? "未知错误" : StrUtil.blankToDefault(error.getMessage(), error.getClass().getSimpleName());
        String text = "[AI 回复失败] " + StrUtil.subPre(detail, MAX_ERROR_TEXT_LENGTH);
        ChatHistory row = ChatHistory.builder()
                .message(text)
                .messageType(ChatMessageTypeEnum.AI_ERROR.getValue())
                .appId(appId)
                .userId(userId)
                .build();
        boolean ok = save(row);
        if (!ok) {
            log.warn("保存 AI 失败记录失败 appId={} userId={}", appId, userId);
        }
    }

    @Override
    public void removeByAppId(Long appId) {
        if (appId == null || appId <= 0) {
            return;
        }
        // 逻辑删除
        UpdateChain.of(ChatHistory.class)
                .set(ChatHistory::getIsDelete, AppConstant.DELETED)
                .where(ChatHistory::getAppId).eq(appId)
                .update();
    }

    @Override
    /**
     * 根据应用ID分页获取聊天历史记录
     * @param request 包含应用ID、分页参数和游标参数的请求对象
     * @param loginUser 当前登录用户信息
     * @return ChatHistoryAppPageVO 包含聊天历史记录列表和分页信息的VO对象
     */
    public ChatHistoryAppPageVO listByAppPage(ChatHistoryAppPageRequest request, User loginUser) {
        // 校验请求参数是否为空
        ThrowUtils.throwIf(request == null, ErrorCode.PARAMS_ERROR);
        Long appId = request.getAppId();
        // 校验应用ID是否合法
        ThrowUtils.throwIf(appId == null || appId <= 0, ErrorCode.PARAMS_ERROR, "应用ID错误");
        // 校验用户是否登录
        ThrowUtils.throwIf(loginUser == null, ErrorCode.NOT_LOGIN_ERROR);

        // 检查游标参数是否完整（createTime和id必须同时存在或同时不存在）
        boolean hasPartialCursor = (request.getCursorBeforeCreateTime() != null) ^ (request.getCursorBeforeId() != null);
        ThrowUtils.throwIf(hasPartialCursor, ErrorCode.PARAMS_ERROR, "游标参数不完整");

        // 设置分页大小，默认为10，最大不超过20
        int pageSize = request.getPageSize() <= 0 ? 10 : request.getPageSize();
        pageSize = Math.min(pageSize, 20);

        // 查询应用信息
        App app = appService.getById(appId);
        // 检查应用是否存在或已被删除
        ThrowUtils.throwIf(app == null || app.getIsDelete() == AppConstant.DELETED, ErrorCode.NOT_FOUND_ERROR, "应用不存在");
        // 检查用户是否有权限（管理员或应用创建者）
        boolean isAdmin = UserConstant.ADMIN_ROLE.equals(loginUser.getUserRole());
        ThrowUtils.throwIf(!isAdmin && !loginUser.getId().equals(app.getUserId()), ErrorCode.NO_AUTH_ERROR);
        // 多取 1 条用于判断是否存在更早消息；库内按时间倒序取，再反转为时间正序
        int fetchLimit = pageSize + 1;
        QueryWrapper pageQw = QueryWrapper.create()
                .where("appId = ?", appId);
        if (request.getCursorBeforeCreateTime() != null) {
            pageQw.and("(createTime < ? OR (createTime = ? AND id < ?))",
                    request.getCursorBeforeCreateTime(),
                    request.getCursorBeforeCreateTime(),
                    request.getCursorBeforeId());
        }
        pageQw.orderBy("createTime", false).orderBy("id", false).limit(fetchLimit);
        List<ChatHistory> raw = list(pageQw);
        Collections.reverse(raw);

        boolean hasMore = raw.size() > pageSize;
        List<ChatHistory> slice = hasMore ? new ArrayList<>(raw.subList(1, raw.size())) : raw;

        // 构建返回VO对象
        ChatHistoryAppPageVO vo = new ChatHistoryAppPageVO();
        vo.setRecords(toVoList(slice));
        vo.setHasMore(hasMore);
        if (CollUtil.isEmpty(slice)) {
            // 如果没有数据，将游标设为null
            vo.setCursorBeforeCreateTime(null);
            vo.setCursorBeforeId(null);
        } else {
            // 设置下一页的游标（当前页最旧记录的时间和ID）
            ChatHistory oldest = slice.get(0);
            vo.setCursorBeforeCreateTime(oldest.getCreateTime());
            vo.setCursorBeforeId(oldest.getId());
        }
        return vo;
    }

    @Override
    /**
     * 分页查询聊天历史记录（管理员视角）
     * @param request 查询请求参数，包含分页信息和查询条件
     * @return 返回分页结果，包含聊天历史记录列表及分页信息
     */
    public Page<ChatHistoryAdminVO> listAdminPage(ChatHistoryAdminQueryRequest request) {
        // 参数校验：如果请求参数为空，则抛出参数异常
        if (request == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求参数为空");
        }
        // 获取分页参数
        long pageNum = request.getPageNum();
        long pageSize = request.getPageSize();
        // 设置默认分页大小为10
        if (pageSize <= 0) {
            pageSize = 10;
        }
        // 限制最大分页大小为50
        pageSize = Math.min(pageSize, 50);

        // 创建查询条件构造器
        QueryWrapper queryWrapper = new QueryWrapper();
        // 按appId查询条件
        if (request.getAppId() != null) {
            queryWrapper.eq("appId", request.getAppId());
        }
        // 按userId查询条件
        if (request.getUserId() != null) {
            queryWrapper.eq("userId", request.getUserId());
        }
        // 按创建时间和ID降序排序
        queryWrapper.orderBy("createTime", false).orderBy("id", false);

        // 执行分页查询，获取实体分页结果
        Page<ChatHistory> entityPage = page(Page.of(pageNum, pageSize), queryWrapper);
        // 创建VO分页对象，保持分页信息一致
        Page<ChatHistoryAdminVO> voPage = new Page<>(pageNum, pageSize, entityPage.getTotalRow());
        // 获取查询结果记录
        List<ChatHistory> records = entityPage.getRecords();
        // 如果结果为空，返回空列表
        if (CollUtil.isEmpty(records)) {
            voPage.setRecords(new ArrayList<>());
            return voPage;
        }

        // 获取所有记录的appId集合
        Set<Long> appIds = records.stream().map(ChatHistory::getAppId).collect(Collectors.toSet());
        // 创建应用查询条件，批量查询应用信息
        QueryWrapper appInQw = new QueryWrapper();
        appInQw.in("id", appIds);
        List<App> apps = appService.list(appInQw);
        // 将应用列表转换为appId到应用名称的映射
        Map<Long, String> appNameMap = apps.stream().collect(Collectors.toMap(App::getId, App::getAppName, (a, b) -> a));

        // 将实体列表转换为VO列表，并设置应用名称
        List<ChatHistoryAdminVO> voList = records.stream().map(h -> {
            ChatHistoryAdminVO av = new ChatHistoryAdminVO();
            BeanUtils.copyProperties(h, av);
            av.setAppName(appNameMap.get(h.getAppId()));
            return av;
        }).collect(Collectors.toList());
        // 设置VO分页的记录列表
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public int loadChatHistoryToMemory(Long appId, MessageWindowChatMemory chatMemory, int maxCount){
        try {
            QueryWrapper queryWrapper = QueryWrapper.create()
                    .eq(ChatHistory::getAppId, appId)
                    .orderBy(ChatHistory::getCreateTime, false)
                    // 在app服务里我是先保存用户对话信息到数据库后调用ai服务，然后ai服务会加载用户的第一条消息，所以需要有偏移量，不要最新的消息
                    .limit(1, maxCount);
            List<ChatHistory> historyList = this.list(queryWrapper);
            if (CollUtil.isNotEmpty(historyList)) {
                return 0;
            }
            // 反转列表，保证（老的在前，新的在后）符合查看消息的情况
            historyList = historyList.reversed();
            // 按照顺序将消息添加到记忆中
            int loadedCount = 0;
            // 先清理历史缓存，防止重复加载
            chatMemory.clear();
            for (ChatHistory history : historyList) {
                if (ChatMessageTypeEnum.USER.getValue().equals(history.getMessageType())) {
                    chatMemory.add(UserMessage.from(history.getMessage()));
                }else if (ChatMessageTypeEnum.AI.getValue().equals(history.getMessageType())) {
                    chatMemory.add(AiMessage.from(history.getMessage()));
                }
                loadedCount++;
            }
            log.info("成功为appId: {} 加载 {} 条历史消息", appId, loadedCount);
            return loadedCount;
        } catch (Exception e) {
            log.error("加载历史消息失败,appId: {} , error: {}", appId ,e.getMessage() ,e);
            // 加载失败不影响系统运行，只是没有历史上下文
            return 0;
        }
    }

    private static List<ChatHistoryVO> toVoList(List<ChatHistory> list) {
        if (CollUtil.isEmpty(list)) {
            return new ArrayList<>();
        }
        return list.stream().map(h -> {
            ChatHistoryVO v = new ChatHistoryVO();
            BeanUtils.copyProperties(h, v);
            return v;
        }).collect(Collectors.toList());
    }

}
