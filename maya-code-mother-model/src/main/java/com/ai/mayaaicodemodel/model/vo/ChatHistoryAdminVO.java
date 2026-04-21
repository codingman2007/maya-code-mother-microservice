package com.ai.mayaaicodemodel.model.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.io.Serial;

/**
 * 管理员查看对话历史（带应用信息）
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ChatHistoryAdminVO extends ChatHistoryVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 应用名称
     */
    private String appName;
}
