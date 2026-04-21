package com.ai.mayaaicodemodel.model.dto.chathistory;

import com.ai.mayaaicodecommon.common.PageRequest;
import lombok.Data;

import java.io.Serializable;
import java.io.Serial;
import java.time.LocalDateTime;

/**
 * 某应用对话历史分页（先加载最新一页，再按游标向前加载更早消息）
 */
@Data
public class ChatHistoryAppPageRequest extends PageRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 应用 id
     */
    private Long appId;

    /**
     * id
     */
    private Long id;

    /**
     * 消息内容
     */
    private String message;


    /**
     * 用户 id
     */
    private Long userId;

    /**
     * 消息类型(user/AI)
     */
    private String messageType;

    /**
     * 游标：当前已展示批次中「最早一条」的创建时间；首次加载不传
     */
    private LocalDateTime cursorBeforeCreateTime;

    /**
     * 游标：当前已展示批次中「最早一条」的 id（与创建时间共同保证顺序稳定）
     */
    private Long cursorBeforeId;
}
