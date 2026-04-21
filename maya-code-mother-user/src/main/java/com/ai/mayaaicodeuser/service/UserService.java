package com.ai.mayaaicodeuser.service;

import com.ai.mayaaicodemodel.model.dto.user.UserQueryRequest;
import com.ai.mayaaicodemodel.model.vo.LoginUserVO;
import com.ai.mayaaicodemodel.model.vo.UserVO;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.service.IService;
import com.ai.mayaaicodemodel.model.entity.User;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

/**
 * 用户 服务层。
 *
 * @author 小曾
 */
public interface UserService extends IService<User> {

    /**
     * 用户注册方法
     * @param username 用户名
     * @param password 密码
     * @param checkPassword 确认密码
     * @return 注册结果，返回long类型，用户ID(雪花生成)
     */
    long userRegister(String username, String password , String checkPassword);

    /**
     * 根据用户信息获取用户脱敏信息
     * @param user 用户实体对象，包含用户的详细信息
     * @return LoginUserVO 登录用户视图对象，通常包含用于前端展示的必要用户信息
     */
    LoginUserVO getLoginuserVo(User user);

    /**
     * 用户登录方法
     * @param username 用户名
     * @param password 密码
     * @return 登录结果，返回long类型，用户ID(雪花生成)
     */
    LoginUserVO userLogin(String username, String password , HttpServletRequest request);

    /**
     * 获取当前登录用户信息
     */
    User getLoginUser(HttpServletRequest request);

    /**
     * 获取脱敏后用户信息
     */
    UserVO getUserVo(User user);

    /**
     * 获取多个脱敏后用户信息
     */
    List<UserVO> getUserVOList(List<User> userList);

    /**
     * 用户登出方法
     */
    boolean userLoginOut(HttpServletRequest request);

    /**
     * 根据查询条件获取查询条件包装器
     * @param userQueryRequest 用户查询请求对象，包含查询条件
     * @return QueryWrapper 查询条件包装器，用于构建查询条件
     */
    QueryWrapper getQueryWrapper(UserQueryRequest userQueryRequest);

    /**
     * 加密密码的方法
     * @param password 原始密码字符串
     * @return 返回加密后的密码字符串
     */
    String getEncryptPassword(String password);
}
