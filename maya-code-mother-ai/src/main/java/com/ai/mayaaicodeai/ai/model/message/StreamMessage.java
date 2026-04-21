package com.ai.mayaaicodeai.ai.model.message;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 流式输出消息父类
 * @author 小曾
 * @version 1.0
 * @className StreamMessage
 * @since 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class StreamMessage {

    /**
     * 消息类型
     */
     private String type;
}
