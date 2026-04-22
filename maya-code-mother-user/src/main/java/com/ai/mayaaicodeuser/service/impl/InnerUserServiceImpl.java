package com.ai.mayaaicodeuser.service.impl;

import com.ai.mayaaicodeclient.innerservice.InnerUserService;
import com.ai.mayaaicodemodel.model.entity.User;
import com.ai.mayaaicodemodel.model.vo.UserVO;
import com.ai.mayaaicodeuser.service.UserService;
import jakarta.annotation.Resource;
import org.apache.dubbo.config.annotation.DubboService;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * 内部服务之间调用的实现类，实现client内的接口，主要用于服务之间调用，不影响对外服务
 * @author 小曾
 * @version 1.0
 * @className InnerUserService
 * @since 1.0
 */
@DubboService // 标记为Dubbo服务，可以对外调用
public class InnerUserServiceImpl implements InnerUserService {

    @Resource
    private UserService userService;

    @Override
    public List<User> listByIds(Collection<? extends Serializable> ids) {
        return userService.listByIds(ids);
    }

    @Override
    public User getById(Serializable id) {
        return userService.getById(id);
    }

    @Override
    public UserVO getUserVo(User user) {
        return userService.getUserVo(user);
    }
}
