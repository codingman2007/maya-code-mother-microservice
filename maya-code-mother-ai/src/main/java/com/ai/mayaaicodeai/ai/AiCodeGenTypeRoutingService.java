package com.ai.mayaaicodeai.ai;

import com.ai.mayaaicodemodel.model.enums.CodeGenTypeEnum;
import dev.langchain4j.service.SystemMessage;

/**
 * AI代码生成类型路由服务接口
 *
 * @author 小曾
 * @version 1.0
 * @className AiCodeGenTypeRoutingService
 * @since 1.0
 */
public interface AiCodeGenTypeRoutingService {

    /**
     * 根据用户需求智能选择代码生成类型
     *
     */
    @SystemMessage(fromResource = "prompt/codegen-routing-system-prompt.txt")
    CodeGenTypeEnum routeCodeGenType(String userPrompt);

}
