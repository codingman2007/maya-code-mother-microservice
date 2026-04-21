package com.ai.mayaaicodeai.ai.tools;

import cn.hutool.core.io.FileUtil;
import cn.hutool.json.JSONObject;
import com.ai.mayaaicodecommon.constant.AppConstant;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.agent.tool.ToolMemoryId;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

/**
 *
 * @author 小曾
 * @version 1.0
 * @className FileWriteTool
 * @since 1.0
 */
@Slf4j
@Component
public class FileWriteTool extends BaseTool{

    /**
     * 写入文件到指定路径的方法
     * @param relativeFilePath 文件的相对路径
     * @param content 要写入文件的内容
     * @param aapId 应用ID，用于确定项目目录
     * @return 操作结果信息
     */
    @Tool("写入文件到指定路径")
    public String writeFile(@P("文件的相对路径") String relativeFilePath, @P("要写入文件的内容") String content,
                            @ToolMemoryId long aapId) {
        try{
            // 创建Path对象表示文件路径
            Path path = Paths.get(relativeFilePath);
            // 判断是否为绝对路径
            if (!path.isAbsolute()) {
                // 相对路径处理
                // 根据aapId构建项目目录名称
                String projectDirName = "vue_project_" + aapId;
                // 构建项目根目录路径
                Path projectRoot = Paths.get(AppConstant.CODE_OUTPUT_ROOT_DIR, projectDirName);
                // 将相对路径解析为相对于项目根目录的绝对路径
                path = projectRoot.resolve(relativeFilePath);
            }
            // 创建父目录（如果不存在）
            Path parentDir = path.getParent();
            if (parentDir != null) {
                Files.createDirectories(parentDir);
            }
            // 写入文件
            Files.write(path, content.getBytes(),
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING);
            log.info("成功写入文件：{} " , path.toAbsolutePath());
            return "文件写入成功：" + relativeFilePath;
        }catch (Exception e){
            String errorMessage = "写入文件失败：" + relativeFilePath + "，错误：" + e.getMessage();
            log.error(errorMessage,e);
            return errorMessage;
        }
    }

    @Override
    public String getToolName() {
        return "writeFile";
    }

    @Override
    public String getDisplayName() {
        return "文件写入";
    }

    @Override
    public String generateToolExecutedResult(JSONObject arguments) {
        String relativeFilePath = arguments.getStr("relativeFilePath");
        String suffix = FileUtil.getSuffix(relativeFilePath);
        String content = arguments.getStr("content");
        return String.format("""
                        [工具调用] %s %s
                        ```%s
                        %s
                        ```
                        """, getDisplayName(), relativeFilePath, suffix, content);
    }
}
