package com.ai.mayaaicodescreenshot.service.impl;

import com.ai.mayaaicodeclient.innerservice.InnerScreenshotService;
import com.ai.mayaaicodescreenshot.service.ScreenshotService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;

/**
 * @author 小曾
 * @version 1.0
 * @className InnerScreenshotServiceImpl
 * @since 1.0
 */
@Slf4j
@DubboService
public class InnerScreenshotServiceImpl implements InnerScreenshotService {

    @Resource
    private ScreenshotService screenshotService;

    @Override
    public String generateAndUploadScreenshot(String webUrl) {
        return screenshotService.generateAndUploadScreenshot(webUrl);
    }
}
