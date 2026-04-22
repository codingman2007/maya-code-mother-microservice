package com.ai.mayaaicodeai.controller;

import com.ai.mayaaicodeai.service.ChatHistoryService;
import com.ai.mayaaicodeclient.innerservice.InnerUserService;
import com.ai.mayaaicodecommon.annotation.AuthCheck;
import com.ai.mayaaicodecommon.common.BaseResponse;
import com.ai.mayaaicodecommon.common.ResultUtils;
import com.ai.mayaaicodecommon.constant.UserConstant;
import com.ai.mayaaicodecommon.exception.ErrorCode;
import com.ai.mayaaicodecommon.exception.ThrowUtils;
import com.ai.mayaaicodemodel.model.dto.chathistory.ChatHistoryAdminQueryRequest;
import com.ai.mayaaicodemodel.model.dto.chathistory.ChatHistoryAppPageRequest;
import com.ai.mayaaicodemodel.model.entity.User;
import com.ai.mayaaicodemodel.model.vo.ChatHistoryAdminVO;
import com.ai.mayaaicodemodel.model.vo.ChatHistoryAppPageVO;
import com.mybatisflex.core.paginate.Page;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 对话历史 控制层。
 *
 * @author 小曾
 */
@RestController
@RequestMapping("/chatHistory")
public class ChatHistoryController {

    @Resource
    private ChatHistoryService chatHistoryService;

    /**
     * 分页查询某应用的对话历史（应用创建者或管理员）。先加载最新一页，再用返回的游标向前加载更早记录。
     */
    @PostMapping("/app/list/page/vo")
    public BaseResponse<ChatHistoryAppPageVO> listAppChatPage(@RequestBody ChatHistoryAppPageRequest request,
                                                             HttpServletRequest httpRequest) {
        ThrowUtils.throwIf(request == null, ErrorCode.PARAMS_ERROR);
        User loginUser = InnerUserService.getLoginUser(httpRequest);
        ChatHistoryAppPageVO vo = chatHistoryService.listByAppPage(request, loginUser);
        return ResultUtils.success(vo);
    }

    /**
     * 分页查询全部对话历史（管理员，按时间降序）
     */
    @PostMapping("/admin/list/page/vo")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Page<ChatHistoryAdminVO>> listChatPageByAdmin(@RequestBody ChatHistoryAdminQueryRequest request) {
        ThrowUtils.throwIf(request == null, ErrorCode.PARAMS_ERROR);
        Page<ChatHistoryAdminVO> page = chatHistoryService.listAdminPage(request);
        return ResultUtils.success(page);
    }
}
