package com.ai.mayaaicodeai.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.ZipUtil;
import com.ai.mayaaicodecommon.exception.BusinessException;
import com.ai.mayaaicodecommon.exception.ErrorCode;
import com.ai.mayaaicodecommon.exception.ThrowUtils;
import com.ai.mayaaicodeai.service.ProjectDownloadService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileFilter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Set;

/**
 * @author 小曾
 * @version 1.0
 * @className ProjectDownloadServiceImpl
 * @since 1.0
 */
@Service
@Slf4j
public class ProjectDownloadServiceImpl implements ProjectDownloadService {

    private static final Set<String> IGNORED_NAMES = Set.of(
            ".git",
            "node_modules",
            "dist",
            "build",
            ".DS_Store",
            ".env",
            "target",
            "mvn",
            ".idea",
            ".vscode"
    );

    private static final Set<String> IGNORED_EXTENSIONS = Set.of(
            ".log",
            ".tmp",
            ".cache"
    );

    @Override
    public void downloadProjectAsZip(String projectPath, String downloadFileName, HttpServletResponse response) {
        // 校验
        ThrowUtils.throwIf(StrUtil.isBlank(projectPath), ErrorCode.PARAMS_ERROR, "项目路径不能为空");
        ThrowUtils.throwIf(StrUtil.isBlank(downloadFileName), ErrorCode.PARAMS_ERROR, "下载文件名不能为空");
        File projectDir = new File(projectPath);
        ThrowUtils.throwIf(!projectDir.exists(), ErrorCode.PARAMS_ERROR, "项目路径不存在");
        ThrowUtils.throwIf(!projectDir.isDirectory(), ErrorCode.PARAMS_ERROR, "项目路径不是一个目录");
        log.info("开始打包下载项目: {} -> {}", projectPath, downloadFileName);
        // 设置HTTP响应头
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/zip");
        response.setHeader("Content-Disposition",
                //不支持中文,就是路径中不要带中文
                String.format("attachment; filename=\"%s.zip\"", downloadFileName));
        // 定义文件过滤器
        FileFilter fileFilter = file -> isPathAllowed(projectDir.toPath(), file.toPath());
        // 压缩
        try {
            // 使用hutool工具类
            ZipUtil.zip(response.getOutputStream(), StandardCharsets.UTF_8, false, fileFilter, projectDir);
            log.info("打包下载项目成功: {} -> {}.zip", projectPath, downloadFileName);
        } catch (Exception e){
            log.error("打包下载项目失败", e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "打包下载项目失败");
        }
    }

    /**
     * 检查指定路径是否在允许的项目根目录范围内
     *
     * @param projectRoot 项目根目录
     * @param fullPath    需要检查的完整路径
     * @return 如果路径在允许范围内返回true，否则返回false
     */
    private boolean isPathAllowed(Path projectRoot, Path fullPath) {
        Path relativePath = projectRoot.relativize(fullPath); // 将完整路径转换为相对于项目根目录的路径
        // 检查路径中的每一部分是否符合要求
        for (Path part : relativePath) { // 遍历路径中的每一部分
            String partName = part.toString(); // 获取当前路径部分的名称
            if (IGNORED_NAMES.contains(partName)) { // 检查是否在忽略名称列表中
                return false; // 忽略指定名称的文件或目录
            }
            if (IGNORED_EXTENSIONS.stream().anyMatch(ext -> partName.toLowerCase().endsWith(ext))) { // 检查文件扩展名是否在忽略列表中
                return false; // 忽略指定扩展名的文件
            }
        }
        return true; // 路径符合要求
    }

}
