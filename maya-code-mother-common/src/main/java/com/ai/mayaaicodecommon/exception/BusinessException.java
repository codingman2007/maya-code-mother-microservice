package com.ai.mayaaicodecommon.exception;

import lombok.Data;

/**
 * @author 小曾
 * @version 1.0
 * @className BusinessException
 * @since 1.0
 */
@Data
public class BusinessException extends RuntimeException{

    /*
    * 错误码
    * */
    private final int code;

    public BusinessException(int code , String message){
        super(message);
        this.code = code;
    }

    public BusinessException(ErrorCode errorCode){
        super(errorCode.getMessage());
        this.code = errorCode.getCode();
    }

    public BusinessException(ErrorCode errorCode, String message){
        super(message);
        this.code = errorCode.getCode();
    }

}
