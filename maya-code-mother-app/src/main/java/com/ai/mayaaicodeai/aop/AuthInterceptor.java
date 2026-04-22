package com.ai.mayaaicodeai.aop;

import com.ai.mayaaicodeclient.innerservice.InnerUserService;
import com.ai.mayaaicodecommon.annotation.AuthCheck;
import com.ai.mayaaicodecommon.exception.BusinessException;
import com.ai.mayaaicodecommon.exception.ErrorCode;
import com.ai.mayaaicodemodel.model.entity.User;
import com.ai.mayaaicodemodel.model.enums.UserRoleEnums;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * @author 小曾
 * @version 1.0
 * @className AuthInterceptor
 * @since 1.0
 */
@Aspect
@Component
@Slf4j
public class AuthInterceptor {

    @Resource
    @Lazy
    private InnerUserService userService;


    /**
     * 环绕通知方法，用于处理带有@AuthCheck注解的方法
     * @param joinPoint 连接点，可以获取目标方法的信息
     * @param authCheck 注解对象，包含注解中的属性值
     * @return 方法执行结果
     * @throws Throwable 方法执行可能抛出的异常
     */
    @Around("@annotation(authCheck)")
    public Object doIntercept(ProceedingJoinPoint joinPoint , AuthCheck authCheck) throws Throwable {
        String mustRole = authCheck.mustRole(); // 获取注解中的mustRole属性值


        RequestAttributes requestAttributes = RequestContextHolder.currentRequestAttributes();
        HttpServletRequest request = ((ServletRequestAttributes) requestAttributes).getRequest();
        // 获得当前登录用户
        User loginUser = InnerUserService.getLoginUser(request);
        // 获取注解方法所需的权限
        UserRoleEnums mustRoleEnum = UserRoleEnums.getEnumByValue(mustRole);

        // 如果这里不需要权限则放行
        if (mustRoleEnum == null) {
            return joinPoint.proceed();
        }
        // 判断当前用户是否具有指定的权限
        UserRoleEnums userRoleEnum = UserRoleEnums.getEnumByValue(loginUser.getUserRole());
        if (userRoleEnum == null ) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        // 判断用户是否符合管理员权限
        if (userRoleEnum.ADMIN.equals(mustRoleEnum) && !userRoleEnum.ADMIN.equals(userRoleEnum)) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        // 因为用户只有两种角色，所以管理员校验通过后可以直接放行（上面也对无权限进行校验
        // 否则通过权限校验
        return joinPoint.proceed();
    }

}
