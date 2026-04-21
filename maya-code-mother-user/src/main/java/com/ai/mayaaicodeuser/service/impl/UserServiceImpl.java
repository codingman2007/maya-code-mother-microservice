package com.ai.mayaaicodeuser.service.impl;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.ai.mayaaicodecommon.constant.UserConstant;
import com.ai.mayaaicodecommon.exception.BusinessException;
import com.ai.mayaaicodecommon.exception.ErrorCode;
import com.ai.mayaaicodemodel.model.dto.user.UserQueryRequest;
import com.ai.mayaaicodemodel.model.enums.UserRoleEnums;
import com.ai.mayaaicodemodel.model.vo.LoginUserVO;
import com.ai.mayaaicodemodel.model.vo.UserVO;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.ai.mayaaicodemodel.model.entity.User;
import com.ai.mayaaicodeuser.mapper.UserMapper;
import com.ai.mayaaicodeuser.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static com.ai.mayaaicodecommon.constant.UserConstant.USER_LOGIN_STATE;

/**
 * 用户 服务层实现。
 *
 * @author 小曾
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User>  implements UserService{

    @Override
    public long userRegister(String userAccount, String password, String checkPassword) {

        // 校验参数
        if (StrUtil.hasBlank(userAccount, password, checkPassword)) {
            throw  new BusinessException(ErrorCode.PARAMS_ERROR , "参数为空");
        }
        if (userAccount.length() < 4 ){
            throw new BusinessException(ErrorCode.PARAMS_ERROR , "用户账号长度不能小于4位");
        }
        if (password.length() < 8 || checkPassword.length() < 8) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR , "密码长度不能小于8位");
        }
        if (!password.equals(checkPassword)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR , "两次输入密码不一致");
        }

        // 查询用户是否存在
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.select();
        queryWrapper.eq("userAccount" , userAccount);
        long count = this.mapper.selectCountByQuery(queryWrapper);
        if (count >= 1) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR , "用户已存在");
        }

        // 加密
        String encryptPassword = getEncryptPassword(password);
        // 保存用户信息
        User newUser = new User();
        newUser.setUserAccount(userAccount);
        newUser.setUserPassword(encryptPassword);
        newUser.setUserRole(UserRoleEnums.USER.getValue());
        // 设置用户名 使用随机数的方式
        newUser.setUserName("用户" + RandomUtil.randomString(10));

        boolean isOk = this.save(newUser);
        if (!isOk) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR , "用户注册失败,数据库错误");
        }

        // 返回ID，这里有主键回传，当插入成功后会有主键回传到newUser对象里
        return newUser.getId();
    }

    @Override
    public LoginUserVO getLoginuserVo(User user) {
        if (user == null) {
            return null;
        }
        LoginUserVO loginUserVO = new LoginUserVO();
        BeanUtil.copyProperties(user , loginUserVO);
        return loginUserVO;
    }

    @Override
    public LoginUserVO userLogin(String userAccount, String password , HttpServletRequest request) {
        // 校验参数
        if (StringUtils.isAnyBlank(userAccount , password)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR , "用户名或密码不能为空");
        }
        if (userAccount.length() < 4){
            throw new BusinessException(ErrorCode.PARAMS_ERROR , "用户名长度不能小于4");
        }
        if (password.length() < 8){
            throw new BusinessException(ErrorCode.PARAMS_ERROR , "密码长度不能小于8");
        }
        // 加密
        String encryptPassword = getEncryptPassword(password);
        // 查询用户信息是否存在
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("userAccount" , userAccount);
        queryWrapper.eq("userPassword" , encryptPassword);
        User user = this.mapper.selectOneByQuery(queryWrapper);
        if (user == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR , "用户名或密码错误");
        }
        // 如果用户存在，记录用户登录状态
        request.getSession().setAttribute(USER_LOGIN_STATE , user);
        // 返回脱敏用户信息类
        return getLoginuserVo(user);
    }

    @Override
    public User getLoginUser(HttpServletRequest request) {
        // 判断用户数是否登录
        Object userObj = request.getSession().getAttribute(USER_LOGIN_STATE);
        User userAccount = (User) userObj;
        if (userAccount == null || userAccount.getId() == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }
        User currentUser = this.getById(userAccount.getId());
        if (currentUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }
        return currentUser;
    }

    @Override
    public UserVO getUserVo(User user) {
        if (user == null) {
            return null;
        }
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user , userVO);
        return userVO;
    }

    @Override
    public List<UserVO> getUserVOList(List<User> userList) {
        if (CollUtil.isEmpty(userList)) {
            return new ArrayList<>();
        }
        return userList.stream().map(this::getUserVo).collect(Collectors.toList());
    }

    @Override
    public boolean userLoginOut(HttpServletRequest request) {
        // 判断是否登录
        if (request.getSession().getAttribute(UserConstant.USER_LOGIN_STATE) == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR , "操作失败，用户未登录");
        }
        // 移除用户登录状态
        request.getSession().removeAttribute(USER_LOGIN_STATE);
        return true;
    }

    @Override
    public QueryWrapper getQueryWrapper(UserQueryRequest userQueryRequest) {
        if (userQueryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR , "参数错误");
        }

        Long id = userQueryRequest.getId();
        String userAccount = userQueryRequest.getUserAccount();
        String userName = userQueryRequest.getUserName();
        String userProfile = userQueryRequest.getUserProfile();
        String userRole = userQueryRequest.getUserRole();
        String sortField = userQueryRequest.getSortField();
        String sortOrder = userQueryRequest.getSortOrder();
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("id" , id)
                .eq("userRole" , userRole)
                .like("userAccount" , userAccount)
                .like("userName" , userName)
                .like("userProfile" , userProfile)
                .orderBy(sortField,"ascend".equals(sortOrder));

        return queryWrapper;
    }

    @Override
    public String getEncryptPassword(String password) {
        // 设置盐值
        final String SALT = "mayacodemother";
        return DigestUtils.md5DigestAsHex((SALT + password).getBytes(StandardCharsets.UTF_8));
    }

}
