package com.ai.mayaaicodecommon.exception;

/**
 * @author 小曾
 * @version 1.0
 * @className ThrowUtils
 * @since 1.0
 */
public class ThrowUtils {

    /**
     * 条件成立抛出异常
     *
     * @methodName: throwIf
     * @param: condition runtimeException
     */
    public static void throwIf(boolean condition,RuntimeException runtimeException) {
        if (condition) {
            throw runtimeException;
        }
    }
    /**
     * 条件成立则抛异常
     *
     * @methodName: throwIf
     * @param: condition errorCode
     */
    public static void throwIf(boolean condition, ErrorCode errorCode) {
        throwIf(condition, new BusinessException(errorCode));
    }

    /**
     * 条件成立则抛异常
     *
     * @methodName: throwIf
     * @param: condition errorCode message
     */
    public static void throwIf(boolean condition, ErrorCode errorCode, String message) {
        throwIf(condition, new BusinessException(errorCode, message));
    }

}
