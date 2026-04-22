package com.ai.mayaaicodeai.core.saver;

import cn.hutool.core.util.StrUtil;
import com.ai.mayaaicodeai.ai.model.MultiFileCodeResult;
import com.ai.mayaaicodecommon.exception.BusinessException;
import com.ai.mayaaicodecommon.exception.ErrorCode;
import com.ai.mayaaicodemodel.model.enums.CodeGenTypeEnum;

/**
 * @author 小曾
 * @version 1.0
 * @className MultiCodeFileSaverTemplate
 * @since 1.0
 */
public class MultiCodeFileSaverTemplate extends CodeFileSaveTemplate<MultiFileCodeResult> {

    private static final String htmlFileName = "index.html";
    private static final String cssFileName = "style.css";
    private static final String jsFileName = "script.js";


    @Override
    protected CodeGenTypeEnum getCodeType() {
        return CodeGenTypeEnum.MULTI_FILE;
    }

    @Override
    protected void saveFile(MultiFileCodeResult result, String baseDirPath) {
        writeToFile(baseDirPath, htmlFileName, result.getHtmlCode());
        writeToFile(baseDirPath, cssFileName, result.getCssCode());
        writeToFile(baseDirPath, jsFileName, result.getJsCode());
    }

    @Override
    protected void validateInput(MultiFileCodeResult result) {
        super.validateInput(result);
        if (StrUtil.isBlank(result.getHtmlCode())) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "HTML代码不能为空");
        }
    }

}
