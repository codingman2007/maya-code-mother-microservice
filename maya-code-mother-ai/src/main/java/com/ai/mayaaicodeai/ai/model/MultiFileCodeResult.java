package com.ai.mayaaicodeai.ai.model;

import dev.langchain4j.model.output.structured.Description;
import lombok.Data;

/**
 * 用于将AI返回的结果转化为该结果形式
 * 多文件代码代码结果
 */
@Data
@Description("生成多文件代码文件的结果")
public class MultiFileCodeResult {

    /**
     * HTML代码
     */
    @Description("HTML代码")
    private String htmlCode;

    /**
     * CSS代码
     */
    @Description("CSS代码")
    private String cssCode;

    /**
     * js代码
     */
    @Description("js代码")
    private String jsCode;

    /**
     * 描述
     */
    @Description("生成代码的描述")
    private String description;
}
