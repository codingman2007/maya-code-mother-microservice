package com.ai.mayaaicodescreenshot;

import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * @author 小曾
 * @version 1.0
 * @className MaYaCodeMotherScreenshotApplication
 * @since 1.0
 */
@EnableDubbo
@SpringBootApplication(scanBasePackages = {
        "com.ai.mayaaicodescreenshot",
        "com.ai.mayaaicodecommon"
})
public class MaYaCodeMotherScreenshotApplication {
    public static void main(String[] args) {
        SpringApplication.run(MaYaCodeMotherScreenshotApplication.class, args);
    }
}
