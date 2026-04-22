package com.ai.mayaaicodeai.service;

import com.ai.mayaaicodemodel.model.dto.chathistory.ChatHistoryAdminQueryRequest;
import com.ai.mayaaicodemodel.model.dto.chathistory.ChatHistoryAppPageRequest;
import com.ai.mayaaicodemodel.model.entity.ChatHistory;
import com.ai.mayaaicodemodel.model.entity.User;
import com.ai.mayaaicodemodel.model.vo.ChatHistoryAdminVO;
import com.ai.mayaaicodemodel.model.vo.ChatHistoryAppPageVO;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.service.IService;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;

/**
 * 对话历史 服务层。
 *
 * @author 小曾
 */
public interface ChatHistoryService extends IService<ChatHistory> {

    /**
     * 保存用户发送的消息
     */
    void saveUserMessage(Long appId, Long userId, String message);

    /**
     * 保存 AI 完整回复（流式结束后拼接的内容）
     */
    void saveAiReply(Long appId, Long userId, String replyContent);

    /**
     * 保存 AI 调用失败记录，保证对话闭环
     */
    void saveAiFailure(Long appId, Long userId, Throwable error);

    /**
     * 删除某应用下全部对话历史（逻辑删除，随应用删除调用）
     */
    void removeByAppId(Long appId);

    /**
     * 应用创建者或管理员分页查询某应用的对话历史（时间正序）
     */
    ChatHistoryAppPageVO listByAppPage(ChatHistoryAppPageRequest request, User loginUser);

    /**
     * 管理员分页查询全部对话历史（按时间降序）
     */
    Page<ChatHistoryAdminVO> listAdminPage(ChatHistoryAdminQueryRequest request);

    /**
     * 将某应用下全部对话历史加载到内存中
     */
    int loadChatHistoryToMemory(Long appId, MessageWindowChatMemory chatMemory, int maxCount);
}
