package com.ai.mayaaicodeai.core.parser;

/**
 * 代码解析器策略接口
 * @author 小曾
 * @version 1.0
 * @className CodeParser
 * @since 1.0
 */
public interface CodeParser<T> {

    /**
     * 解析代码内容
     * @param codeContent 原代码内容
     * @return 返回解析后的结果对象
     */
    T praseCode(String codeContent); // 方法声明，用于解析代码内容

}
