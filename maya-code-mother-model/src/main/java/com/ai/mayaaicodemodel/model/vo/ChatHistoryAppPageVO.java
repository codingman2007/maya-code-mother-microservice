package com.ai.mayaaicodemodel.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.io.Serial;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 应用对话历史分页结果（时间正序，便于前端按聊天顺序渲染）
 */
@Data
public class ChatHistoryAppPageVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private List<ChatHistoryVO> records;

    /**
     * 是否还有更早的消息可加载
     */
    private Boolean hasMore;

    /**
     * 本页最早一条的创建时间，作为下次「向前加载」的游标；无数据时为 null
     */
    private LocalDateTime cursorBeforeCreateTime;

    /**
     * 本页最早一条的 id
     */
    private Long cursorBeforeId;
}
