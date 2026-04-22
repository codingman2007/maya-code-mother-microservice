package com.ai.mayaaicodescreenshot.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.ai.mayaaicodecommon.exception.BusinessException;
import com.ai.mayaaicodecommon.exception.ErrorCode;
import com.ai.mayaaicodecommon.exception.ThrowUtils;
import com.ai.mayaaicodecommon.manager.CosManager;
import com.ai.mayaaicodescreenshot.service.ScreenshotService;
import com.ai.mayaaicodescreenshot.util.WebScreenshotUtils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * @author 小曾
 * @version 1.0
 * @className ScreenshotServiceImpl
 * @since 1.0
 */
@Service
@Slf4j
public class ScreenshotServiceImpl implements ScreenshotService {

    @Resource
    private CosManager cosManager;

    /**
     * 上传截图到COS 并返回COS的访问路径
     *
     * @methodName: generateAndUploadScreenshot
     * @param: url 需要截图的网页Url
     * @return: String COS的访问路径
     */
    @Override
    public String generateAndUploadScreenshot(String url) {
        if (StrUtil.isBlank(url))
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "URL不能为空");
        log.info("开始生成并上传网页截图，URL：{}", url);
        // 调用 WebScreenshotUtils 工具类生成并上传截图
        String localScreenshotPath = WebScreenshotUtils.saveWebPageScreenshot(url);
        ThrowUtils.throwIf(StrUtil.isBlank(localScreenshotPath), ErrorCode.SYSTEM_ERROR, "生成截图失败");
        try {
            // 上传到COS 对象存储
            String cosUrl = uploadScreenshotToCos(localScreenshotPath);
            ThrowUtils.throwIf(StrUtil.isBlank(cosUrl), ErrorCode.SYSTEM_ERROR, "上传截图到COS失败");
            log.info("截图上传成功，URL：{}", cosUrl);
            return cosUrl;
        } finally {
            // 清理本地文件
            cleanupLocalFile(localScreenshotPath);
        }
    }

    /**
     * 上传截图到COS对象存储
     *
     */
    private String uploadScreenshotToCos(String localScreenshotPath) {
        if (StrUtil.isBlank(localScreenshotPath)) {
            return null;
        }

        File screenshotFile = new File(localScreenshotPath);
        if (!screenshotFile.exists()) {
            log.error("截图文件不存在: {}", localScreenshotPath);
            return null;
        }
        // 上传到COS对象存储
        String fileName = UUID.randomUUID().toString().substring(0, 8) + "_compressed.jpg";
        String cosKey = generateScreenshotKey(fileName);
        return cosManager.uploadFile(cosKey, screenshotFile);
    }

    /**
     * 生成截图的对象存储键
     * 格式：/screenshots/{年}/{月}/{日}/{文件名}
     *
     */
    private String generateScreenshotKey(String fileName) {
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        return String.format("/screenshot/%s/%s", datePath, fileName);
    }

    /**
     * 清理本地文件
     *
     */
    private void cleanupLocalFile(String localFilePath) {
        File localFile = new File(localFilePath);
        if (localFile.exists()) {
            FileUtil.del(localFile);
            log.info("本地截图文件已删除: {}", localFilePath);
        }
    }

}
