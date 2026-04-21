package com.ai.mayaaicodeai.ai;

import com.ai.mayaaicodeai.ai.model.HtmlCodeResult;
import com.ai.mayaaicodeai.ai.model.MultiFileCodeResult;
import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.TokenStream;
import dev.langchain4j.service.UserMessage;
import reactor.core.publisher.Flux;

/**
 * @author 小曾
 * @version 1.0
 * @className AiCodeGeneratorService
 * @since 1.0
 */
public interface AiCodeGeneratorService {

    /**
     * 生成代码的方法  结构化输出
     * @param userMassage 用户提示词
     * @return AI的输出结果
     */
    @SystemMessage(fromResource = "prompt/codegen-html-system-prompt.txt")
    HtmlCodeResult generateHtmlCode(String userMassage);

    /**
     * 生成多文件代码的方法  结构化输出
     * @param userMassage 用户提示词
     * @return AI的输出结果
     */
    @SystemMessage(fromResource = "prompt/codegen-multi-file-system-prompt.txt")
    MultiFileCodeResult generateMultiFileCode(String userMassage);

    /**
     * 生成代码的方法   流式、响应式编程
     * @param userMassage 用户提示词
     * @return AI的输出结果
     */
    @SystemMessage(fromResource = "prompt/codegen-html-system-prompt.txt")
    Flux<String> generateHtmlCodeSteam(String userMassage);

    /**
     * 生成多文件代码的方法,流式、响应式编程
     * @param userMassage 用户提示词
     * @return AI的输出结果
     */
    @SystemMessage(fromResource = "prompt/codegen-multi-file-system-prompt.txt")
    Flux<String> generateMultiFileCodeSteam(String userMassage);

    /**
     * 生成Vue项目代码的方法,流式、响应式编程
     * @param userMassage 用户提示词
     * @param AppId 应用id，并标识MemoryId，以方便tools工具的调用，使用langcha4j的工具上下文
     * @return AI的输出结果
     */
    @SystemMessage(fromResource = "prompt/codegen-vue-project-system-prompt.txt")
    TokenStream generateVueProjectCodeSteam(@MemoryId long AppId, @UserMessage String userMassage);

}
