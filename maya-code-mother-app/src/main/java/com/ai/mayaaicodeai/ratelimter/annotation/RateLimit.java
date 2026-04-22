package com.ai.mayaaicodeai.ratelimter.annotation;

import com.ai.mayaaicodeai.ratelimter.enums.RateLimitType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 自定义限流注解 ReteLimit
 * 用于标记需要限流的方法或类
 *
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimit {


    /**
     * 限流的键值
     * 用于唯一标识一个限流规则
     *
     */
    String key() default "";    // 默认键值为空字符串


    /**
     * 限流速率
     * 表示在指定时间间隔内允许的最大访问次数
     *
     */
    int rate() default 10;    // 默认速率为10次/单位时间


    /**
     * 限流时间间隔
     * 单位通常为秒
     *
     */
    int rateInterval() default 1;    // 默认时间间隔为1秒


    /**
     * 限流类型
     * 指定限流是基于用户、IP还是其他维度
     *
     */
    RateLimitType limitType() default RateLimitType.USER;    // 默认限流类型为USER


    /**
     * 限流提示消息
     * 当触发限流时返回给用户的提示信息
     *
     */
    String message() default "访问过于频繁，请稍后再试";    // 默认提示消息

}
