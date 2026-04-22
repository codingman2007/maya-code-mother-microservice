package com.ai.mayaaicodescreenshot.service;

import lombok.extern.slf4j.Slf4j;

/**
 * 截图服务
 * @author 小曾
 * @version 1.0
 * @className ScreenshotService
 * @since 1.0
 */
public interface ScreenshotService {

    /**
     * 生成并上传截图的方法(通用的）
     * @param url 需要生成截图的网页URL地址
     * @return 返回生成的截图信息，可能是截图的URL或其他标识符
     */
    String generateAndUploadScreenshot(String url);

}
