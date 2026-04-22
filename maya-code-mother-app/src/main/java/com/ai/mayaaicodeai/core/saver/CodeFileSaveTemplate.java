package com.ai.mayaaicodeai.core.saver;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.ai.mayaaicodecommon.constant.AppConstant;
import com.ai.mayaaicodecommon.exception.BusinessException;
import com.ai.mayaaicodecommon.exception.ErrorCode;
import com.ai.mayaaicodemodel.model.enums.CodeGenTypeEnum;
import java.io.File;
import java.nio.charset.StandardCharsets;

/**
 * 抽象代码文件保存模板
 * @author 小曾
 * @version 1.0
 * @className CodeFileSaveTemplate
 * @since 1.0
 */
public abstract class CodeFileSaveTemplate<T> {

    //定义一个文件保存根目录 (当前项目路径 + tmp/code_output/)
    private static final String FILE_SAVE_ROOT_DIR = AppConstant.CODE_OUTPUT_ROOT_DIR;

    /**
     * 保存代码并返回文件目录对象的流程模版
     * @param result 需要保存的代码内容 appId 应用id
     * @return 返回保存后的文件目录对象
     */
    public final File saveCode(T result , Long appId){
        // 1、验证输入参数的有效性
        validateInput(result);
        // 2、构建目录
        String baseDirPath = buildUniqueDir(appId);
        // 3、保存文件（交给子类）
        saveFile(result,baseDirPath);
        // 4、返回文件目录对象
        return new File(baseDirPath);
    }



    /**
     * 验证输入结果对象的有效性
     * @param result 需要验证的结果对象
     * @throws BusinessException 当结果对象为空时抛出业务异常
     */
    protected void validateInput(T result) {
    // 判断结果对象是否为null
        if (result == null){
        // 如果结果对象为空，抛出业务异常，提示保存文件失败
            throw new BusinessException(ErrorCode.SYSTEM_ERROR,"保存文件失败，结果对象为空");
        }
    }

    /**
     * 保存单个文件的方法
     * @param dirPath 文件所在目录路径
     * @param fileName 文件名
     * @param content 要写入文件的内容
     */
    protected final void writeToFile(String dirPath , String fileName , String content){
        if (StrUtil.isNotBlank(content)){
            // 构建完整的文件路径，使用系统相关的分隔符
            String filePath = dirPath + File.separator + fileName;
            // 使用FileUtil工具类将内容以UTF-8编码写入指定路径的文件中
            FileUtil.writeString(content, filePath, StandardCharsets.UTF_8);
        }
    }

    /**
     * 构建文件的唯一路径（tmp/code_output/bizType_雪花id）
     * 该方法根据业务类型和雪花算法生成的唯一ID创建目录路径
     * @return 返回构建完成的完整目录路径
     */
    private String buildUniqueDir(Long appId){
        if (appId == null){
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"保存文件失败，应用Id为空");
        }
        String codeType = getCodeType().getValue();
        // 使用业务类型和雪花算法生成的ID拼接成唯一目录名
        String uniqueDir = StrUtil.format("{}_{}" , codeType, appId);
        // 拼接完整的目录路径，使用系统默认的文件分隔符
        String dirPath = FILE_SAVE_ROOT_DIR + File.separator + uniqueDir;
        // 创建目录，如果目录已存在则不创建
        FileUtil.mkdir(dirPath);
        // 返回创建完成的目录路径
        return dirPath;
    }

    /**
     * 保存文件到指定目录
     * @param result 需要保存的数据结果
     * @param baseDirPath 文件保存的基础目录路径
     */
    protected abstract void saveFile(T result, String baseDirPath);

    /**
     * 获取代码生成类型
     * 该方法由子类实现，返回具体的代码生成类型
     *
     * @return CodeGenTypeEnum 枚举类型，表示不同的代码生成类型
     */
    protected abstract CodeGenTypeEnum getCodeType();

}
