package com.ai.mayaaicodeuser.controller;

import cn.hutool.core.bean.BeanUtil;
import com.ai.mayaaicodemodel.model.dto.user.*;
import com.ai.mayaaicodecommon.annotation.AuthCheck;
import com.ai.mayaaicodecommon.common.BaseResponse;
import com.ai.mayaaicodecommon.common.DeleteRequest;
import com.ai.mayaaicodecommon.common.ResultUtils;
import com.ai.mayaaicodecommon.constant.UserConstant;
import com.ai.mayaaicodecommon.exception.BusinessException;
import com.ai.mayaaicodecommon.exception.ErrorCode;
import com.ai.mayaaicodecommon.exception.ThrowUtils;
import com.ai.mayaaicodemodel.model.vo.LoginUserVO;
import com.ai.mayaaicodemodel.model.vo.UserVO;
import com.mybatisflex.core.paginate.Page;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;
import com.ai.mayaaicodemodel.model.entity.User;
import com.ai.mayaaicodeuser.service.UserService;

import java.util.List;

/**
 * 用户 控制层。
 *
 * @author 小曾
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private UserService userService;


    /**
     * 用户注册方法
     * @param userRegisterRequest 用户注册请求参数，包含注册所需的所有信息
     * @return 返回注册结果，通常是用户ID或表示成功状态的数值
     */
    @PostMapping("/register")
    public BaseResponse<Long> register(@RequestBody UserRegisterRequest userRegisterRequest){
        ThrowUtils.throwIf(userRegisterRequest == null , ErrorCode.PARAMS_ERROR);
        String userAccount = userRegisterRequest.getUserAccount();
        String userPassword = userRegisterRequest.getUserPassword();
        String checkPassword = userRegisterRequest.getCheckPassword();

        long result = userService.userRegister(userAccount, userPassword, checkPassword);
        return ResultUtils.success(result);
    }

    /**
     * 用户登录接口
     * @param userLoginRequest 用户登录请求参数，包含用户名和密码等信息
     * @param request HTTP请求对象，用于获取请求相关信息
     * @return BaseResponse<LoginUserVO> 返回登录结果，包含登录用户信息
     */
    @PostMapping("/login")
    public BaseResponse<LoginUserVO> userLogin(@RequestBody UserLoginRequest userLoginRequest , HttpServletRequest request){
        ThrowUtils.throwIf(userLoginRequest == null , ErrorCode.PARAMS_ERROR);
        String userAccount = userLoginRequest.getUserAccount();
        String userPassword = userLoginRequest.getUserPassword();
        // 调用用户服务处理登录逻辑
        LoginUserVO loginUserVO = userService.userLogin(userAccount, userPassword, request);
        return ResultUtils.success(loginUserVO);
    }

    @GetMapping("/get/login")
    public BaseResponse<LoginUserVO> getLoginUser(HttpServletRequest request){
        User loginUser = userService.getLoginUser(request);
        return ResultUtils.success(userService.getLoginuserVo(loginUser));
    }

    @PostMapping("/logout")
    public BaseResponse<Boolean> userLogout(HttpServletRequest request){
        ThrowUtils.throwIf(request == null , ErrorCode.PARAMS_ERROR);
        return ResultUtils.success(userService.userLoginOut(request));
    }

    /**
     * 保存用户。
     *
     * @param userAddRequest 用户请求封装类
     * @return {@code true} 保存成功，{@code false} 保存失败
     */
    @PostMapping("/add")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Long> addUser(@RequestBody UserAddRequest userAddRequest) {
        ThrowUtils.throwIf(userAddRequest == null, ErrorCode.PARAMS_ERROR);
        User user = new User();
        BeanUtils.copyProperties(userAddRequest, user);
        final String DEFAULT_PASSWORD = "123456";
        user.setUserPassword(DEFAULT_PASSWORD);
        boolean result = userService.save(user);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return ResultUtils.success(user.getId());
    }


    /**
     * 根据用户ID获取用户信息接口
     * 需要管理员权限才能访问
     *
     * @param id 用户ID，通过请求参数传递
     * @return 返回包含用户信息的BaseResponse，其中数据类型为UserVO
     */
    @GetMapping("/get")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)  // 权限检查，要求必须是管理员角色
    public BaseResponse<User> getUserById(long id) {
        ThrowUtils.throwIf(id <= 0 , ErrorCode.PARAMS_ERROR);
        User user = userService.getById(id);
        ThrowUtils.throwIf(user == null, ErrorCode.NOT_FOUND_ERROR);
        return ResultUtils.success(user);
    }

    /**
     * 获取用户脱敏后的信息
     * @param id 用户ID
     * @return 返回用户视图对象
     */
    @GetMapping("/get/vo")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)  // 权限检查，要求必须是管理员角色
    public BaseResponse<UserVO> getUserVoById(long id) {
        BaseResponse<User> response = getUserById(id);
        User user = response.getData();
        return ResultUtils.success(userService.getUserVo(user));
    }

    /**
     * 删除接口
     * 使用DELETE方法，删除指定ID的用户
     * 需要管理员权限才能访问
     *
     * @param deleteRequest 包含要删除的用户ID的请求对象
     * @return 返回操作结果，true表示删除成功，false表示删除失败
     */
    @DeleteMapping("/delete")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)  // 权限检查，要求必须是管理员角色
    public BaseResponse<Boolean> deleteUser(@RequestBody DeleteRequest deleteRequest) {
    // 参数校验：检查请求对象是否为空或ID是否有效（小于等于0）
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
    // 调用服务层方法删除指定ID的用户
        boolean isOk = userService.removeById(deleteRequest.getId());
    // 返回操作结果
        return ResultUtils.success(isOk);
    }

    /**
     * 更新用户信息的接口
     * @PutMapping 映射HTTP的PUT请求，对应更新操作
     * @AuthCheck 权限检查注解，确保只有管理员角色可以访问此接口
     */
    @PutMapping("/update")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)  // 权限检查，要求必须是管理员角色
    public BaseResponse<Boolean> updateUser(@RequestBody UserUpdateRequest userUpdateRequest) {
    // 参数校验：如果请求体为空，则抛出参数错误异常
        if (userUpdateRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
    // 创建用户对象并复制请求体的属性
        User user = new User();
        BeanUtil.copyProperties(userUpdateRequest, user);
    // 调用服务层更新用户信息，如果更新失败则抛出操作错误异常
        boolean isOk = userService.updateById(user);
        ThrowUtils.throwIf(!isOk , ErrorCode.OPERATION_ERROR);
    // 返回成功响应，包含更新成功的标志
        return ResultUtils.success(true);
    }

    /**
     * 分页获取用户封装列表（仅管理员）
     *
     * @param userQueryRequest 查询请求参数
     */
    @PostMapping("/list/page/vo")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Page<UserVO>> listUserVOByPage(@RequestBody UserQueryRequest userQueryRequest) {
        ThrowUtils.throwIf(userQueryRequest == null, ErrorCode.PARAMS_ERROR);
        long pageNum = userQueryRequest.getPageNum();
        long pageSize = userQueryRequest.getPageSize();
        Page<User> userPage = userService.page(Page.of(pageNum, pageSize),
                userService.getQueryWrapper(userQueryRequest));
        // 数据脱敏
        Page<UserVO> userVOPage = new Page<>(pageNum, pageSize, userPage.getTotalRow());
        List<UserVO> userVOList = userService.getUserVOList(userPage.getRecords());
        userVOPage.setRecords(userVOList);
        return ResultUtils.success(userVOPage);
    }

}
