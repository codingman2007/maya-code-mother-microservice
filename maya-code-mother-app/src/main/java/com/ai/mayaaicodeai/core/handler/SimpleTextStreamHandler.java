package com.ai.mayaaicodeai.core.handler;

import com.ai.mayaaicodemodel.model.entity.User;
import com.ai.mayaaicodeai.service.ChatHistoryService;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;

/**
 * 简单文本流处理器
 * 处理 HTML 和 MULTI_FILE 类型的流式响应
 */
@Slf4j
public class SimpleTextStreamHandler {

    /**
     * 处理传统流（HTML, MULTI_FILE）
     * 直接收集完整的文本响应
     *
     * @param originFlux         原始流
     * @param chatHistoryService 聊天历史服务
     * @param appId              应用ID
     * @param loginUser          登录用户
     * @return 处理后的流
     */
    public Flux<String> handle(Flux<String> originFlux,
                               ChatHistoryService chatHistoryService,
                               long appId, User loginUser) {
        // 保存AI回复 - 使用StringBuilder收集完整响应（必须在链式调用中生效）
        StringBuilder aiResponseBuilder = new StringBuilder();

        // 正确链式调用doOnNext/doOnComplete/doOnError并返回转换后的Flux
        // 之前的问题：只对originFlux调用操作符但返回了原始flux，导致side-effect未生效，aiResponseBuilder始终为空
        return originFlux
                .doOnNext(chunk -> {
                    // 实时收集AI回复数据并拼接
                    aiResponseBuilder.append(chunk);
                    log.debug("AI回复片段: {}", chunk);
                })
                // 流完成时，保存完整的AI消息到对话历史（解决无法存储AI对话信息的问题）
                .doOnComplete(() -> {
                    String fullAiResponse = aiResponseBuilder.toString();
                    log.info("AI回复完成，保存到聊天历史，长度: {}", fullAiResponse.length());
                    chatHistoryService.saveAiReply(appId, loginUser.getId(), fullAiResponse);
                })
                // 发生错误时，保存错误信息到对话历史
                .doOnError(err -> {
                    log.error("AI流处理出错", err);
                    chatHistoryService.saveAiFailure(appId, loginUser.getId(), err);
                });
    }
}

