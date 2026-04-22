package com.ai.mayaaicodeai.core.saver;

import cn.hutool.core.util.StrUtil;
import com.ai.mayaaicodeai.ai.model.HtmlCodeResult;
import com.ai.mayaaicodecommon.exception.BusinessException;
import com.ai.mayaaicodecommon.exception.ErrorCode;
import com.ai.mayaaicodemodel.model.enums.CodeGenTypeEnum;

/**
 * @author 小曾
 * @version 1.0
 * @className HtmlCodeFileSaverTemplate
 * @since 1.0
 */
public class HtmlCodeFileSaverTemplate extends CodeFileSaveTemplate<HtmlCodeResult>{

    private static final String fileName = "index.html";

    @Override
    protected CodeGenTypeEnum getCodeType() {
        return CodeGenTypeEnum.HTML;
    }

    @Override
    /**
     * 保存HTML代码结果到文件
     * @param result 包含HTML代码的结果对象
     * @param baseDirPath 基础目录路径，用于保存文件
     */
    protected void saveFile(HtmlCodeResult result, String baseDirPath) {
        writeToFile(baseDirPath, fileName, result.getHtmlCode());
    }

    @Override
    protected void validateInput(HtmlCodeResult result) {
        super.validateInput(result);
        if (StrUtil.isBlank(result.getHtmlCode())) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "HTML代码不能为空");
        }
    }

}
