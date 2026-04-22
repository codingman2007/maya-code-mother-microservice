package com.ai.mayaaicodeai.core;

import cn.hutool.json.JSONUtil;
import com.ai.mayaaicodeai.ai.AiCodeGeneratorService;
import com.ai.mayaaicodeai.ai.AiGeneratorServiceFactory;
import com.ai.mayaaicodeai.ai.model.HtmlCodeResult;
import com.ai.mayaaicodeai.ai.model.MultiFileCodeResult;
import com.ai.mayaaicodeai.ai.model.message.AiResponseMessage;
import com.ai.mayaaicodeai.ai.model.message.ToolExecutedMessage;
import com.ai.mayaaicodeai.ai.model.message.ToolRequestMessage;
import com.ai.mayaaicodecommon.constant.AppConstant;
import com.ai.mayaaicodeai.core.builder.VueProjectBuilder;
import com.ai.mayaaicodeai.core.parser.CodeParserExecutor;
import com.ai.mayaaicodeai.core.saver.CodeFileSaverExecutor;
import com.ai.mayaaicodecommon.exception.BusinessException;
import com.ai.mayaaicodecommon.exception.ErrorCode;
import com.ai.mayaaicodemodel.model.enums.CodeGenTypeEnum;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.service.TokenStream;
import dev.langchain4j.service.tool.ToolExecution;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.io.File;

/**
 * Ai 代码生成门面类，组合代码生成和保存功能
 *
 * @author 小曾
 * @version 1.0
 * @className AiCodeGeneratorFacade
 * @since 1.0
 */
@Service
@Slf4j
public class AiCodeGeneratorFacade {

    @Resource
    private AiGeneratorServiceFactory aiGeneratorServiceFactory;

    @Resource
    private VueProjectBuilder vueProjectBuilder;

    /**
     * 根据用户输入和代码生成类型生成并保存代码(统一入口：根据类型生成代码)
     *
     * @param userMassage     用户输入的消息
     * @param codeGenTypeEnum 代码生成类型枚举
     * @return 生成的代码文件
     * @throws BusinessException 当生成类型为空或不支持时抛出
     */
    public File generateAndSaveCode(String userMassage, CodeGenTypeEnum codeGenTypeEnum, Long appId) {
        // 检查代码生成类型是否为空，为空则抛出参数错误异常
        if (codeGenTypeEnum == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "生成类型为空");
        }
        // 根据appId获得AI服务实例
        AiCodeGeneratorService aiCodeGeneratorService = aiGeneratorServiceFactory.getAiCodeGeneratorService(appId, codeGenTypeEnum);
        // 根据不同的代码生成类型调用相应的生成方法
        return switch (codeGenTypeEnum) {
            // 当类型为HTML时，生成并保存HTML代码
            case HTML -> {
                // 调用AI代码生成服务生成HTML代码
                HtmlCodeResult result = aiCodeGeneratorService.generateHtmlCode(userMassage);
                // 调用代码执行器 将生成的代码保存到服务器并返回文件对象
                yield CodeFileSaverExecutor.executeSaver(result, CodeGenTypeEnum.HTML, appId);
            }
            // 当类型为MULTI_FILE时，生成并保存多文件代码
            case MULTI_FILE -> {
                // 调用AI代码生成服务，根据用户消息生成多文件代码
                MultiFileCodeResult result = aiCodeGeneratorService.generateMultiFileCode(userMassage);
                // 调用代码保存执行器 将生成的HTML代码保存到服务器，并返回保存的文件对象
                yield CodeFileSaverExecutor.executeSaver(result, CodeGenTypeEnum.MULTI_FILE, appId);
            }
            // 默认情况，抛出系统错误异常，表示不支持的生成类型
            default ->
                    throw new BusinessException(ErrorCode.SYSTEM_ERROR, "不支持的生成类型" + codeGenTypeEnum.getValue());
        };
    }

    /**
     * 根据用户输入和代码生成类型生成并保存代码(统一入口：根据类型生成代码  流式)
     *
     * @param userMassage     用户输入的消息
     * @param codeGenTypeEnum 代码生成类型枚举
     * @param appId           应用id
     * @return 生成的代码文件
     * @throws BusinessException 当生成类型为空或不支持时抛出
     */
    public Flux<String> generateAndSaveCodeStream(String userMassage, CodeGenTypeEnum codeGenTypeEnum, Long appId) {
        // 检查代码生成类型是否为空，为空则抛出参数错误异常
        if (codeGenTypeEnum == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "生成类型为空");
        }
        // 根据appId获得AI服务实例
        AiCodeGeneratorService aiCodeGeneratorService = aiGeneratorServiceFactory.getAiCodeGeneratorService(appId, codeGenTypeEnum);
        // 根据不同的代码生成类型调用相应的生成方法
        return switch (codeGenTypeEnum) {
            // 当类型为HTML时，生成并保存HTML代码
            case HTML -> {
                Flux<String> codeSteam = aiCodeGeneratorService.generateHtmlCodeSteam(userMassage);
                yield processCodeStream(codeSteam, CodeGenTypeEnum.HTML, appId);
            }
            // 当类型为MULTI_FILE时，生成并保存多文件代码
            case MULTI_FILE -> {
                Flux<String> codeSteam = aiCodeGeneratorService.generateMultiFileCodeSteam(userMassage);
                yield processCodeStream(codeSteam, CodeGenTypeEnum.MULTI_FILE, appId);
            }
            case VUE_PROJECT -> {
                TokenStream tokenStream = aiCodeGeneratorService.generateVueProjectCodeSteam(appId, userMassage);
                yield processTokenStream(tokenStream,appId);
            }
            // 默认情况，抛出系统错误异常，表示不支持的生成类型
            default ->
                    throw new BusinessException(ErrorCode.SYSTEM_ERROR, "不支持的生成类型" + codeGenTypeEnum.getValue());
        };
    }

    /**
     * 将 TokenStream 转换为 Flux<String>，并传递工具调用信息
     * 该方法创建一个响应式流，用于处理和转换 TokenStream 的事件
     *
     * @param tokenStream TokenStream 对象，包含流式响应数据
     * @param appId 应用id
     * @return Flux<String> 流式响应，包含 JSON 格式的消息
     */
    private Flux<String> processTokenStream(TokenStream tokenStream , Long appId) {
        // 使用 Flux.create 创建响应式流，sink 用于发送事件
        return Flux.create(sink -> {
            // 注册部分响应回调，当收到部分响应时将其转换为 JSON 并发送
            tokenStream.onPartialResponse((String partialResponse) -> {
                        // 将部分响应封装为 AiResponseMessage 并转换为 JSON
                        AiResponseMessage aiResponseMessage = new AiResponseMessage(partialResponse);
                        sink.next(JSONUtil.toJsonStr(aiResponseMessage));
                    })
                    // 注册工具执行请求回调，当收到工具执行请求时转换为 JSON 并发送
                    .onPartialToolExecutionRequest((index, toolExecutionRequest) -> {
                        // 将工具执行请求封装为 ToolRequestMessage 并转换为 JSON
                        ToolRequestMessage toolRequestMessage = new ToolRequestMessage(toolExecutionRequest);
                        sink.next(JSONUtil.toJsonStr(toolRequestMessage));
                    })
                    // 注册工具执行完成回调，当工具执行完成时转换为 JSON 并发送
                    .onToolExecuted((ToolExecution toolExecution) -> {
                        // 将工具执行结果封装为 ToolExecutedMessage 并转换为 JSON
                        ToolExecutedMessage toolExecutedMessage = new ToolExecutedMessage(toolExecution);
                        sink.next(JSONUtil.toJsonStr(toolExecutedMessage));
                    })
                    // 注册响应完成回调，当整个响应完成时完成流
                    .onCompleteResponse((ChatResponse response) -> {
                        // 执行Vue 项目构造 （同步执行，确保预览时项目已经就绪）
                        String projectPath = AppConstant.CODE_OUTPUT_ROOT_DIR + "/vue_project_" + appId;
                        vueProjectBuilder.buildProject(projectPath);

                        sink.complete();
                    })
                    // 注册错误回调，当发生错误时处理并传播错误
                    .onError((Throwable error) -> {
                        error.printStackTrace();
                        sink.error(error);
                    })
                    // 启动 TokenStream 开始处理
                    .start();
        });
    }


    /**
     * 通用的代码流的方法，接收一个代码流和代码生成类型作为参数
     *
     * @param codeStream  代码流，包含多个代码片段
     * @param codeGenType 代码生成类型，用于确定如何解析和保存代码
     * @param appId       应用id
     * @return 返回处理后的Flux流
     */
    private Flux<String> processCodeStream(Flux<String> codeStream, CodeGenTypeEnum codeGenType, Long appId) {
        // 使用StringBuilder来累积代码片段，用于后续合并完整的代码
        StringBuilder codeBuilder = new StringBuilder();
        // 处理代码流，使用doOnNext和doOnComplete进行副作用操作
        return codeStream.doOnNext(chunk -> {
            //实时收集代码片段，将每个片段追加到StringBuilder中
            codeBuilder.append(chunk);
        }).doOnComplete(() -> {
            try {
                // 将获得来的所有块转换为String
                String completeCode = codeBuilder.toString();
                // 使用执行器 解析AI生成的数据
                Object parserResult = CodeParserExecutor.executeParser(completeCode, codeGenType);
                // 使用文件保存执行器 保存到本地
                File MultiFileCodeDir = CodeFileSaverExecutor.executeSaver(parserResult, codeGenType, appId);
                log.info("保存文件文件成功，文件路径为:{}", MultiFileCodeDir.getAbsolutePath());
            } catch (Exception e) {
                log.error("保存文件文件失败", e.getMessage());
            }
        });
    }

}
