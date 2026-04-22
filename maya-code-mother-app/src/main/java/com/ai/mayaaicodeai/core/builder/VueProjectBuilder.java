package com.ai.mayaaicodeai.core.builder;

import cn.hutool.core.util.RuntimeUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.concurrent.TimeUnit;

/**
 * 构建Vue项目
 *
 * @author 小曾
 * @version 1.0
 * @className VueProjectBuilder
 * @since 1.0
 */
@Slf4j
@Component
public class VueProjectBuilder {

    /**
     * 异步构建Vue项目的方法
     *
     * @param projectPath 项目路径
     */
    public void buildProjectAsync(String projectPath) {
        // 使用虚拟线程异步执行构建任务
        // 线程名称包含时间戳，确保唯一性
        Thread.ofVirtual().name("vue-build-" + System.currentTimeMillis())
                .start(() -> {
                    try {
                        // 调用实际构建方法
                        buildProject(projectPath);
                    } catch (Exception e) {
                        // 捕获并记录构建过程中的异常
                        log.error("异步构建 Vue 项目异常：{}", e.getMessage(), e);
                    }
                });
    }

    /**
     * 构建 Vue 项目
     *
     * @param projectPath 项目根目录路径
     * @return 是否构建成功
     */
    public boolean buildProject(String projectPath) {
        File projectDir = new File(projectPath);
        if (!projectDir.exists() || !projectDir.isDirectory()) {
            log.error("项目目录不存在: {}", projectPath);
            return false;
        }
        // 检查 package.json 是否存在
        File packageJson = new File(projectDir, "package.json");
        if (!packageJson.exists()) {
            log.error("package.json 文件不存在: {}", packageJson.getAbsolutePath());
            return false;
        }
        log.info("开始构建 Vue 项目: {}", projectPath);
        // 执行 npm install
        if (!executeNpmInstall(projectDir)) {
            log.error("npm install 执行失败");
            return false;
        }
        // 执行 npm run build
        if (!executeNpmBuild(projectDir)) {
            log.error("npm run build 执行失败");
            return false;
        }
        // 验证 dist 目录是否生成
        File distDir = new File(projectDir, "dist");
        if (!distDir.exists()) {
            log.error("构建完成但 dist 目录未生成: {}", distDir.getAbsolutePath());
            return false;
        }
        log.info("Vue 项目构建成功，dist 目录: {}", distDir.getAbsolutePath());
        return true;
    }


    /**
     * 执行 npm install 命令
     */
    private boolean executeNpmInstall(File projectDir) {
        log.info("执行 npm install...");
        String command = String.format("%s install", buildCommand("npm"));
        return executeCommand(projectDir, command, 300); // 5分钟超时
    }

    /**
     * 执行 npm run build 命令
     */
    private boolean executeNpmBuild(File projectDir) {
        log.info("执行 npm run build...");
        String command = String.format("%s run build", buildCommand("npm"));
        return executeCommand(projectDir, command, 180); // 3分钟超时
    }

    /**
     * 判断当前操作系统是否为Windows系统
     *
     * @return 如果操作系统是Windows则返回true，否则返回false
     */
    private boolean isWindows() {
        // 获取操作系统名称并转换为小写
        return System.getProperty("os.name").toLowerCase().contains("windows");
    }

    /**
     * 构建适合当前操作系统的命令
     * 根据操作系统类型决定命令的后缀名
     *
     * @param command 原始命令字符串
     * @return 返回添加了适当后缀的命令字符串
     */
    private String buildCommand(String command) {
        // 判断当前操作系统是否为Windows系统
        if (isWindows()) {
            // 如果是Windows系统，为命令添加.cmd后缀
            return command + ".cmd";
        }
        // 非Windows系统直接返回原始命令
        return command;
    }

    /**
     * 执行命令
     *
     * @param workingDir     工作目录
     * @param command        命令字符串
     * @param timeoutSeconds 超时时间（秒）
     * @return 是否执行成功
     */
    private boolean executeCommand(File workingDir, String command, int timeoutSeconds) {
        try {
            log.info("在目录 {} 中执行命令: {}", workingDir.getAbsolutePath(), command);
            Process process = RuntimeUtil.exec(
                    null,
                    workingDir,
                    command.split("\\s+") // 命令分割为数组
            );
            // 等待进程完成，设置超时
            boolean finished = process.waitFor(timeoutSeconds, TimeUnit.SECONDS);
            if (!finished) {
                log.error("命令执行超时（{}秒），强制终止进程", timeoutSeconds);
                process.destroyForcibly();
                return false;
            }
            int exitCode = process.exitValue();
            if (exitCode == 0) {
                log.info("命令执行成功: {}", command);
                return true;
            } else {
                log.error("命令执行失败，退出码: {}", exitCode);
                return false;
            }
        } catch (Exception e) {
            log.error("执行命令失败: {}, 错误信息: {}", command, e.getMessage());
            return false;
        }
    }
}
