package com.ai.mayaaicodeai.core;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.ai.mayaaicodeai.ai.model.HtmlCodeResult;
import com.ai.mayaaicodeai.ai.model.MultiFileCodeResult;
import com.ai.mayaaicodemodel.model.enums.CodeGenTypeEnum;

import java.io.File;
import java.nio.charset.StandardCharsets;

/**
 * 文件保存器
 * @author 小曾
 * @version 1.0
 * @className CodeFileServer
 * @since 1.0
 */
@Deprecated
public class CodeFileServer {

    //定义一个文件保存根目录 (当前项目路径 + tmp/code_output/)
    private static final String FILE_SAVE_ROOT_DIR = System.getProperty("user.dir") + "/tmp/code_output";
    /**
     * 保存HTML代码到指定目录
     * @param htmlCodeResult 包含HTML代码的结果对象
     * @return 返回保存HTML文件的File对象
     */
    public static File saveHtmlCode(HtmlCodeResult htmlCodeResult){
    // 构建唯一目录路径，基于代码生成类型HTML的值
        String baseDirPath = buildUniqueDir(CodeGenTypeEnum.HTML.getValue());
    // 将HTML代码写入到指定目录下的index.html文件中
        writeToFile(baseDirPath, "index.html" ,htmlCodeResult.getHtmlCode());
    // 返回保存HTML文件的目录File对象
        return new File(baseDirPath);
    }

    /**
     * 保存多文件代码
     * @Param MultiFileCodeResult 包含多文件代码的结果对象
     * @return 返回保存多文件目录的File对象
     */
    public static File saveMultiFileCode(MultiFileCodeResult result){
        String baseDirPath = buildUniqueDir(CodeGenTypeEnum.MULTI_FILE.getValue());
        writeToFile(baseDirPath, "index.html" ,result.getHtmlCode());
        writeToFile(baseDirPath, "style.css" ,result.getCssCode());
        writeToFile(baseDirPath, "script.js" ,result.getJsCode());
        return new File(baseDirPath);
    }

    /**
     * 构建文件的唯一路径（tmp/code_output/bizType_雪花id）
     * 该方法根据业务类型和雪花算法生成的唯一ID创建目录路径
     * @param bizType 业务类型标识符
     * @return 返回构建完成的完整目录路径
     */
    private static String buildUniqueDir(String bizType){
    // 使用业务类型和雪花算法生成的ID拼接成唯一目录名
        String uniqueDir = StrUtil.format("{}_{}" , bizType, IdUtil.getSnowflakeNextIdStr());
    // 拼接完整的目录路径，使用系统默认的文件分隔符
        String dirPath = FILE_SAVE_ROOT_DIR + File.separator + uniqueDir;
    // 创建目录，如果目录已存在则不创建
        FileUtil.mkdir(dirPath);
    // 返回创建完成的目录路径
        return dirPath;
    }

    /**
     * 保存单个文件的方法
     * @param dirPath 文件所在目录路径
     * @param fileName 文件名
     * @param content 要写入文件的内容
     */
    private static void writeToFile(String dirPath , String fileName , String content){
    // 构建完整的文件路径，使用系统相关的分隔符
        String filePath = dirPath + File.separator + fileName;
    // 使用FileUtil工具类将内容以UTF-8编码写入指定路径的文件中
        FileUtil.writeString(content, filePath, StandardCharsets.UTF_8);
    }
}
