package com.ai.mayaaicodeai.core.saver;

import com.ai.mayaaicodeai.ai.model.HtmlCodeResult;
import com.ai.mayaaicodeai.ai.model.MultiFileCodeResult;
import com.ai.mayaaicodecommon.exception.BusinessException;
import com.ai.mayaaicodecommon.exception.ErrorCode;
import com.ai.mayaaicodemodel.model.enums.CodeGenTypeEnum;

import java.io.File;

/**
 * @author 小曾
 * @version 1.0
 * @className CodeFileSaverExecutor
 * @since 1.0
 */
public class CodeFileSaverExecutor {

    private static final HtmlCodeFileSaverTemplate htmlCodeFileSaverTemplate = new HtmlCodeFileSaverTemplate();
    private static final MultiCodeFileSaverTemplate multiCodeFileSaverTemplate = new MultiCodeFileSaverTemplate();

    public static File executeSaver(Object codeResult, CodeGenTypeEnum codeGenTypeEnum ,Long appId) {
        return switch (codeGenTypeEnum) {
            case HTML -> htmlCodeFileSaverTemplate.saveCode((HtmlCodeResult) codeResult ,appId);
            case MULTI_FILE -> multiCodeFileSaverTemplate.saveCode((MultiFileCodeResult) codeResult ,appId);
            default -> throw new BusinessException(ErrorCode.SYSTEM_ERROR, "不支持的代码生成类型");
        };
    }

}
