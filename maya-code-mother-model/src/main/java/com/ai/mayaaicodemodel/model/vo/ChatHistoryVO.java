package com.ai.mayaaicodemodel.model.vo;

import com.ai.mayaaicodemodel.model.enums.ChatMessageTypeEnum;
import lombok.Data;

import java.io.Serializable;
import java.io.Serial;
import java.time.LocalDateTime;

/**
 * 对话历史视图（应用内查询）
 */
@Data
public class ChatHistoryVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private String message;

    /**
     * {@link ChatMessageTypeEnum} 的 value
     */
    private String messageType;

    private Long appId;

    private Long userId;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
