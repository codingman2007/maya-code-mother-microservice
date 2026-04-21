package com.ai.mayaaicodemodel.model.dto.user;

import lombok.Data;

import java.io.Serializable;

/**
 * @author 小曾
 * @version 1.0
 * @className UserRegisterRequest
 * @since 1.0
 */
@Data
public class UserRegisterRequest implements Serializable {

    private static final long serialVersionUID = 1L;
    /**
    * 账号
    */
    private String userAccount;

    /**
     * 密码
     */
    private String userPassword;

    /**
     * 确认密码
     */
    private String checkPassword;

}
