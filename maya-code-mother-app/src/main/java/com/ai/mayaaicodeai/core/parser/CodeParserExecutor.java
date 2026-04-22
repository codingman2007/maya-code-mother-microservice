package com.ai.mayaaicodeai.core.parser;

import com.ai.mayaaicodecommon.exception.BusinessException;
import com.ai.mayaaicodecommon.exception.ErrorCode;
import com.ai.mayaaicodemodel.model.enums.CodeGenTypeEnum;

/**
 * 代码解析执行器
 * 根据代码生成类型执行相应的解析逻辑
 *
 * @author 小曾
 * @version 1.0
 * @className CodeParserExecutor
 * @since 1.0
 */
public class CodeParserExecutor {

    // 声明HTML代码解析器，使用final修饰确保不可变
    private static final HtmlCodeParser htmlCodeParser = new HtmlCodeParser();
    // 声明多文件代码解析器，使用final修饰确保不可变
    private static final MultiFileCodeParser multiFileCodeParser = new MultiFileCodeParser();

    /**
     * 根据代码生成类型执行相应的解析逻辑
     *
     * @param codeContent 需要解析的代码内容
     * @param codeGenTypeEnum 代码生成类型枚举
     * @return 解析后的结果对象
     * @throws BusinessException 当遇到不支持的代码生成类型时抛出
     */
    public static Object executeParser(String codeContent, CodeGenTypeEnum codeGenTypeEnum) {
        return switch (codeGenTypeEnum) {
            case HTML -> htmlCodeParser.praseCode(codeContent);
            case MULTI_FILE -> multiFileCodeParser.praseCode(codeContent);
            default -> throw new BusinessException(ErrorCode.SYSTEM_ERROR, "不支持的代码生成类型");
        };
    }
}
