package com.ai.mayaaicodemodel.model.dto.chathistory;

import com.ai.mayaaicodecommon.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.io.Serial;

/**
 * 管理员查询全站对话历史
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ChatHistoryAdminQueryRequest extends PageRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 按应用 id 筛选（可选）
     */
    private Long appId;

    /**
     * 按对话所属用户 id 筛选（可选）
     */
    private Long userId;
}
