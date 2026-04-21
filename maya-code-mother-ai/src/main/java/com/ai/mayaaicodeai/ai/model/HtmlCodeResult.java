package com.ai.mayaaicodeai.ai.model;

import dev.langchain4j.model.output.structured.Description;
import lombok.Data;

/**
 * 用于将AI返回的结果转化为该结果形式
 * HTML代码结果
 */
@Data
@Description("生成 HTML 代码文件的结果") // 注释让ai更加了解这个转换代表的含义
public class HtmlCodeResult {

    /**
     * HTML代码
     */
    @Description("HTML代码")
    private String htmlCode;

    /**
     * 描述
     */
    @Description("生成代码的描述")
    private String description;
}
