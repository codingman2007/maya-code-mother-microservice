package com.ai.mayaaicodeai.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.ai.mayaaicodeai.ai.AiCodeGenTypeRoutingService;
import com.ai.mayaaicodeai.ai.AiCodeGenTypeRoutingServiceFactory;
import com.ai.mayaaicodeclient.innerservice.InnerScreenshotService;
import com.ai.mayaaicodeclient.innerservice.InnerUserService;
import com.ai.mayaaicodecommon.constant.AppConstant;
import com.ai.mayaaicodeai.core.AiCodeGeneratorFacade;
import com.ai.mayaaicodeai.core.builder.VueProjectBuilder;
import com.ai.mayaaicodeai.core.handler.StreamHandlerExecutor;
import com.ai.mayaaicodecommon.exception.BusinessException;
import com.ai.mayaaicodecommon.exception.ErrorCode;
import com.ai.mayaaicodecommon.exception.ThrowUtils;
import com.ai.mayaaicodeai.mapper.AppMapper;
import com.ai.mayaaicodemodel.model.dto.app.AppAddRequest;
import com.ai.mayaaicodemodel.model.dto.app.AppQueryRequest;
import com.ai.mayaaicodemodel.model.entity.App;
import com.ai.mayaaicodemodel.model.entity.User;
import com.ai.mayaaicodemodel.model.enums.CodeGenTypeEnum;
import com.ai.mayaaicodemodel.model.vo.AppVO;
import com.ai.mayaaicodemodel.model.vo.UserVO;
import com.ai.mayaaicodeai.service.AppService;
import com.ai.mayaaicodeai.service.ChatHistoryService;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;

import java.io.File;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 应用 服务层实现。
 *
 * @author 小曾
 */
@Service
@Slf4j
public class AppServiceImpl extends ServiceImpl<AppMapper, App> implements AppService {

    @Resource
    @Lazy
    private InnerUserService userService;

    @Resource
    private AiCodeGeneratorFacade aiCodeGeneratorFacade;

    @Resource
    private ChatHistoryService chatHistoryService;

    @Resource
    private StreamHandlerExecutor streamHandlerExecutor;

    @Resource
    private VueProjectBuilder vueProjectBuilder;

    @Resource
    @Lazy
    private InnerScreenshotService screenshotService;

    @Resource
    private AiCodeGenTypeRoutingServiceFactory aiCodeGenTypeRoutingServiceFactory;

    /**
     * 根据ID删除应用，并处理相关的聊天历史记录
     * 添加事务，确保操作的原子性，当发生任何异常时都会回滚
     *
     * @param id 要删除的应用ID，必须是可序列化的类型
     * @return 删除操作是否成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class) // 声明事务，指定对所有异常都进行回滚
    public boolean removeById(Serializable id) {
        // 检查ID是否为Number类型，如果是则处理相关的聊天历史记录
        if (id instanceof Number number) {
            // 将ID转换为long类型，删除对应的聊天历史记录
            chatHistoryService.removeByAppId(number.longValue());
        }
        // 调用父类的removeById方法删除应用
        return super.removeById(id);
    }

    @Override
    public Flux<String> chatToGenCode(Long appId, String message, User loginUser) {
        // 参数校验
        ThrowUtils.throwIf(appId == null || appId <= 0, ErrorCode.PARAMS_ERROR, "应用ID不能为空");
        ThrowUtils.throwIf(StrUtil.isBlank(message), ErrorCode.PARAMS_ERROR, "提示词不能为空");
        // 查询应用信息
        App app = this.getById(appId);
        ThrowUtils.throwIf(app == null, ErrorCode.PARAMS_ERROR, "应用不存在");
        // 权限校验，仅本人可以和自己的应用对话
        if (!app.getUserId().equals(loginUser.getId())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "无权限访问应用");
        }
        // 获得应用代码生成类型
        String codeGenType = app.getCodeGenType();
        CodeGenTypeEnum codeGenTypeEnum = CodeGenTypeEnum.getEnumByValue(codeGenType);
        if (codeGenTypeEnum == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "应用代码生成类型错误");
        }
        // 保存用户消息
        chatHistoryService.saveUserMessage(appId, loginUser.getId(), message);
        // 调用AI生成代码
        Flux<String> codeStream = aiCodeGeneratorFacade.generateAndSaveCodeStream(message, codeGenTypeEnum, appId);
        // 收集AI响应的内容，并且在完成后保存记录到对话记录
        return streamHandlerExecutor.doExecute(codeStream, chatHistoryService, appId, loginUser, codeGenTypeEnum);
    }


    /**
     * 创建应用方法
     *
     * @param appAddRequest 应用添加请求对象，包含应用的基本信息
     * @param loginUser 当前登录用户对象
     * @return Long 创建成功后返回的应用ID
     */
    @Override
    public Long createApp(AppAddRequest appAddRequest, User loginUser) {
        // 创建新的App对象
        App app = new App();
        // 从请求中获取初始化提示词
        String initPrompt = appAddRequest.getInitPrompt();
        // 将请求对象的属性复制到App对象中
        BeanUtils.copyProperties(appAddRequest, app);
        // 检查初始化提示词是否为空，为空则抛出参数错误异常
        if (StrUtil.isBlank(initPrompt)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "初始化 Prompt 不能为空");
        }
        // 应用名称暂时定为提示词的12个字
        app.setAppName(initPrompt.substring(0, Math.min(initPrompt.length(), 12)));
        // 使用多例模式生成Ai路由ChatModel
        AiCodeGenTypeRoutingService aiCodeGenTypeRoutingService = aiCodeGenTypeRoutingServiceFactory.createAiCodeGenTypeRoutingService();
        // 根据ai智能选择代码类型
        CodeGenTypeEnum selectedCodeGenType = aiCodeGenTypeRoutingService.routeCodeGenType(initPrompt);
        app.setCodeGenType(selectedCodeGenType.getValue());
        // 设置用户id
        app.setUserId(loginUser.getId());
        // 保存应用信息
        boolean result = this.save(app);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        log.info("创建应用成功，应用ID：{} , 类型：{}", app.getId(),selectedCodeGenType.getValue());
        return app.getId();
    }

    @Override
    public String deployApp(Long appId, User loginUser) {

        // 参数校验
        ThrowUtils.throwIf(appId == null || appId <= 0, ErrorCode.PARAMS_ERROR, "应用ID不能为空");
        ThrowUtils.throwIf(loginUser == null, ErrorCode.NOT_LOGIN_ERROR, "用户未登录");
        // 查询应用信息
        App app = this.getById(appId);
        ThrowUtils.throwIf(app == null, ErrorCode.PARAMS_ERROR, "应用不存在");
        // 权限校验
        if (!app.getUserId().equals(loginUser.getId())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "无权限访问应用");
        }
        // 检查是否已有deploykey
        String deployKey = app.getDeployKey();
        //如果没有就生成6位deployKey
        if (StrUtil.isBlank(app.getDeployKey())) {
            // 有可能会重复，但是概率不高，且数据库以及设计唯一键。万一重复相对于用用户只是重新点一次部署
            deployKey = RandomUtil.randomString(6);
        }
        //获取代码生成类型，获取原始代码生成路径(应用访问目录)
        String codeGenType = app.getCodeGenType();
        String sourceDirName = codeGenType + "_" + appId;
        String sourceDirPath = AppConstant.CODE_OUTPUT_ROOT_DIR + File.separator + sourceDirName;
        //检查路径是否存在
        File sourceDir = new File(sourceDirPath);
        if (!sourceDir.exists() || !sourceDir.isDirectory()) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "应用代码路径不存在，请先生成应用");
        }
        // Vue项目特殊处理，执行构建
        CodeGenTypeEnum genTypeEnum = CodeGenTypeEnum.getEnumByValue(codeGenType);
        if (genTypeEnum == CodeGenTypeEnum.VUE_PROJECT) {
            // vue项目需要构建
            boolean buildSuccess = vueProjectBuilder.buildProject(sourceDirPath);
            ThrowUtils.throwIf(!buildSuccess, ErrorCode.SYSTEM_ERROR, "Vue项目构建失败,请重试");
            // 检查 dist 目录是否存在
            File distDir = new File(sourceDirPath, "dist");
            ThrowUtils.throwIf(!distDir.exists(), ErrorCode.SYSTEM_ERROR, "Vue项目构建完成,但并没有生成dist目录,请重试");
            // 构建完成后，需要将构建后的文件复制到部署目录
            sourceDir = distDir;
        }
        // 复制文件到部署目录
        String deployDirPath = AppConstant.CODE_DEPLOY_ROOT_DIR + File.separator + deployKey;
        try {
            FileUtil.copyContent(sourceDir, new File(deployDirPath), true);
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "部署失败：" + e.getMessage());
        }
        // 更新数据库
        App updateApp = new App();
        updateApp.setId(appId);
        updateApp.setDeployKey(deployKey);
        updateApp.setDeployedTime(LocalDateTime.now());
        boolean result = this.updateById(updateApp);
        ThrowUtils.throwIf(!result, ErrorCode.SYSTEM_ERROR, "更新应用部署信息失败");
        // 得到可访问的url
        String appDeployUrl = String.format("%s/%s", AppConstant.CODE_DEPLOY_HOST, deployKey);
        // 异步生成截图并更新应用封面
        generateAppScreenshotAsync(appId, appDeployUrl);
        return appDeployUrl;
    }

    /**
     * 异步生成应用截图并更新封面
     *
     * @methodName: generateAppScreenshotAsync
     * @param: appId appDeployUrl
     */
    @Override
    public void generateAppScreenshotAsync(long appId, String appDeployUrl) {
        // 启用虚拟线程并执行
        Thread.startVirtualThread(() -> {
            // 调用截图服务生成截图并上传
            String screenshotUrl = screenshotService.generateAndUploadScreenshot(appDeployUrl);
            // 更新应用封面
            App app = new App();
            app.setId(appId);
            app.setCover(screenshotUrl);
            boolean updated = this.updateById(app);
            ThrowUtils.throwIf(!updated, ErrorCode.OPERATION_ERROR, "更新应用封面失败");
        });
    }

    @Override
    /**
     * 校验应用对象的参数合法性
     * @param app 待校验的应用对象
     * @throws BusinessException 当参数不合法时抛出业务异常
     */
    public void validApp(App app) {
        // 检查应用对象是否为空
        if (app == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        // 获取应用对象的各个属性
        String appName = app.getAppName();
        String initPrompt = app.getInitPrompt();
        String codeGenType = app.getCodeGenType();

        // 有参数则校验
        // 校验应用名称长度，不能超过80个字符
        if (StrUtil.isNotBlank(appName) && appName.length() > 80) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "应用名称过长");
        }
        // 校验初始化Prompt长度，不能超过5000个字符
        if (StrUtil.isNotBlank(initPrompt) && initPrompt.length() > 5000) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "初始化 Prompt 过长");
        }
        // 校验代码生成类型是否为支持的枚举值
        if (StrUtil.isNotBlank(codeGenType) && CodeGenTypeEnum.getEnumByValue(codeGenType) == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "不支持的代码生成类型");
        }
    }

    @Override
    /**
     * 将App实体对象转换为AppVO视图对象
     * @param app App实体对象，包含应用的基本信息
     * @return AppVO 视图对象，用于前端展示，包含应用详细信息及关联用户信息
     */
    public AppVO getAppVO(App app) {
        // 如果传入的app对象为null，直接返回null
        if (app == null) {
            return null;
        }
        // 创建AppVO对象，用于存储转换后的视图数据
        AppVO appVO = new AppVO();
        // 使用BeanUtils复制app对象的属性到appVO
        BeanUtils.copyProperties(app, appVO);
        // 获取应用关联的用户ID
        Long userId = app.getUserId();
        // 如果用户ID不为空，则查询用户信息并设置到appVO中
        if (userId != null) {
            User user = userService.getById(userId);
            // 获取用户的视图对象并设置到appVO中
            appVO.setUser(userService.getUserVo(user));
        }
        return appVO;
    }

    /**
     * 根据应用查询请求条件构建查询包装器
     *
     * @param appQueryRequest 应用查询请求对象，包含查询条件
     * @return QueryWrapper 构建好的查询包装器，用于数据库查询
     * @throws BusinessException 当请求参数为空时抛出业务异常
     */
    @Override
    public QueryWrapper getQueryWrapper(AppQueryRequest appQueryRequest) {
        // 检查请求参数是否为空，为空则抛出参数异常
        if (appQueryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求参数为空");
        }
        // 从请求对象中获取各个查询条件
        Long id = appQueryRequest.getId();
        String appName = appQueryRequest.getAppName();
        String cover = appQueryRequest.getCover();
        String initPrompt = appQueryRequest.getInitPrompt();
        String codeGenType = appQueryRequest.getCodeGenType();
        String deployKey = appQueryRequest.getDeployKey();
        Integer priority = appQueryRequest.getPriority();
        Long userId = appQueryRequest.getUserId();
        String sortField = appQueryRequest.getSortField();
        String sortOrder = appQueryRequest.getSortOrder();

        // 创建查询包装器并设置查询条件
        QueryWrapper queryWrapper = new QueryWrapper();
        // 精确匹配条件
        queryWrapper.eq("id", id)
                .eq("userId", userId)
                .eq("codeGenType", codeGenType)
                .eq("priority", priority)
                .eq("deployKey", deployKey)
                // 模糊匹配条件
                .like("appName", appName)
                .like("cover", cover)
                .like("initPrompt", initPrompt)
                // 排序条件
                .orderBy(sortField, "ascend".equals(sortOrder));

        // 返回构建好的查询包装器
        return queryWrapper;
    }

    @Override
    /**
     * 获取应用视图对象列表
     * @param appList 应用实体列表
     * @return 应用视图对象列表，包含用户信息
     */
    public List<AppVO> getAppVOList(List<App> appList) {
        // 如果应用列表为空，直接返回空列表
        if (CollUtil.isEmpty(appList)) {
            return new ArrayList<>();
        }
        // 从应用列表中提取所有用户ID并去重
        Set<Long> userIds = appList.stream()
                .map(App::getUserId)
                .collect(Collectors.toSet());
        // 根据用户ID批量查询用户信息，并转换为视图对象映射
        Map<Long, UserVO> userVOMap = userService.listByIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, userService::getUserVo));
        // 遍历应用列表，为每个应用添加用户信息并转换为视图对象
        return appList.stream().map(app -> {
            AppVO appVO = getAppVO(app);
            UserVO userVO = userVOMap.get(app.getUserId());
            appVO.setUser(userVO);
            return appVO;
        }).collect(Collectors.toList());
    }

    @Override
    /**
     * 分页查询当前用户的应用列表
     * @param appQueryRequest 应用查询请求参数，包含分页信息和查询条件
     * @param request HTTP请求对象，用于获取当前登录用户信息
     * @return 返回分页后的应用视图对象(AppVO)列表
     * @throws BusinessException 当查询请求参数为null时抛出参数错误异常
     */
    public Page<AppVO> listMyAppVOByPage(AppQueryRequest appQueryRequest, HttpServletRequest request) {
        if (appQueryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR); // 参数校验，如果查询请求为空则抛出异常
        }
        // 仅展示当前用户的数据
        User loginUser = InnerUserService.getLoginUser(request); // 获取当前登录用户信息
        appQueryRequest.setUserId(loginUser.getId()); // 设置查询条件为当前用户ID

        long pageNum = appQueryRequest.getPageNum(); // 获取请求的页码
        long pageSize = Math.min(appQueryRequest.getPageSize(), 20); // 最多20条 // 限制每页最大显示20条记录

        // 执行分页查询，获取应用实体列表
        Page<App> appPage = this.page(Page.of(pageNum, pageSize),
                getQueryWrapper(appQueryRequest));

        // 创建应用视图对象分页结果，并设置总记录数
        Page<AppVO> appVOPage = new Page<>(pageNum, pageSize, appPage.getTotalRow());
        // 将应用实体列表转换为视图对象列表
        List<AppVO> appVOList = getAppVOList(appPage.getRecords());
        // 设置视图对象列表到分页结果中
        appVOPage.setRecords(appVOList);
        return appVOPage; // 返回分页后的应用视图对象列表
    }

    @Override
    /**
     * 分页查询精选应用列表
     * @param appQueryRequest 应用查询请求参数，包含分页信息和查询条件
     * @return 返回分页后的精选应用视图对象(AppVO)列表
     * @throws BusinessException 当查询请求参数为null时抛出参数错误异常
     */
    public Page<AppVO> listGoodAppVoByPage(AppQueryRequest appQueryRequest) {
        if (appQueryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        long pageNum = appQueryRequest.getPageNum();
        long pageSize = Math.min(appQueryRequest.getPageSize(), 20); // 最多20条

        // 精选应用：优先级 > 0 且未删除
        appQueryRequest.setPriority(AppConstant.GOOD_APP_PRIORITY);
        QueryWrapper queryWrapper = getQueryWrapper(appQueryRequest);
        queryWrapper.eq("isDelete", 0); // 设置未删除的条件

        Page<App> appPage = this.page(Page.of(pageNum, pageSize), queryWrapper);

        Page<AppVO> appVOPage = new Page<>(pageNum, pageSize, appPage.getTotalRow());
        List<AppVO> appVOList = getAppVOList(appPage.getRecords());
        appVOPage.setRecords(appVOList);
        return appVOPage; // 返回分页后的精选应用视图对象列表
    }

}
