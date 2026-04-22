package com.ai.mayaaicodeai.service;

import com.ai.mayaaicodemodel.model.dto.app.AppAddRequest;
import com.ai.mayaaicodemodel.model.dto.app.AppQueryRequest;
import com.ai.mayaaicodemodel.model.entity.App;
import com.ai.mayaaicodemodel.model.entity.User;
import com.ai.mayaaicodemodel.model.vo.AppVO;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.service.IService;
import jakarta.servlet.http.HttpServletRequest;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * 应用 服务层。
 *
 * @author 小曾
 */
public interface AppService extends IService<App> {

    /**
     * 通过聊天生成应用代码
     */
    Flux<String> chatToGenCode(Long appId, String message, User loginUser);

    /**
     * 创建app应用，并返回appId
     */
    Long createApp(AppAddRequest appAddRequest, User loginUser);

    /**
     * 部署应用程序的方法 返回访问地址
     */
    String deployApp(Long appId , User loginUser);

    /**
     * 异步生成应用截图并更新封面
     */
    void generateAppScreenshotAsync(long appId, String appDeployUrl);

    /**
     * 校验
     */
    void validApp(App app);

    /**
     * 获取脱敏后的应用信息
     */
    AppVO getAppVO(App app);

    /**
     * 获取脱敏后的应用列表
     */
    List<AppVO> getAppVOList(List<App> appList);

    /**
     * 根据查询条件获取查询条件包装器
     */
    QueryWrapper getQueryWrapper(AppQueryRequest appQueryRequest);

    /**
     * 用户分页查询自己的应用
     */
    Page<AppVO> listMyAppVOByPage(AppQueryRequest appQueryRequest, HttpServletRequest request);

    /**
     * 分页查询精选的应用列表
     */
    Page<AppVO> listGoodAppVoByPage(AppQueryRequest appQueryRequest);

}
