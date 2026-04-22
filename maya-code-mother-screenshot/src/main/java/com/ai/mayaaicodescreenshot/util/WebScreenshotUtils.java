package com.ai.mayaaicodescreenshot.util;

import cn.hutool.core.img.ImgUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.ai.mayaaicodecommon.exception.BusinessException;
import com.ai.mayaaicodecommon.exception.ErrorCode;
import io.github.bonigarcia.wdm.WebDriverManager;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.time.Duration;
import java.util.UUID;

/**
 * @author 小曾
 * @version 1.0
 * @className WebScreenshoutUtils
 * @since 1.0
 */
@Slf4j
public class WebScreenshotUtils {

    private static final WebDriver webDriver;

    static {
        final int DEFAULT_WIDTH = 1600;
        final int DEFAULT_HEIGHT = 900;
        webDriver = initChromeDriver(DEFAULT_WIDTH, DEFAULT_HEIGHT);
    }

    @PreDestroy
    public void destroy() {
        webDriver.quit();
    }


    /**
     * 保存网页截图的方法
     *
     * @param webUrl 需要截图的网页URL
     * @return 返回压缩后的图片路径，如果失败则返回null
     */
    public static String saveWebPageScreenshot(String webUrl) {
        // 校验传入的URL是否为空
        if (StrUtil.isBlank(webUrl)) {
            log.error("网页截图地址不能为空");
            return null;
        }
        try {
            // 创建临时目录，使用UUID前8位作为目录标识
            String rootPath = System.getProperty("user.dir") + "/tmp/screenshots/" + UUID.randomUUID().toString().substring(0, 8);
            FileUtil.mkdir(rootPath);
            // 图片后缀
            final String IMAGE_SUFFIX = ".png";
            // 截图文件名
            String imagePath = rootPath + File.separator + RandomUtil.randomNumbers(5) + IMAGE_SUFFIX;
            // 打开网页
            webDriver.get(webUrl);
            // 等待网页加载
            waitForPageLoad(webDriver);
            // 截图
            byte[] screenshotBytes = ((TakesScreenshot) webDriver).getScreenshotAs(OutputType.BYTES);
            saveImage(screenshotBytes, imagePath);
            log.info("网页截图成功，截图文件路径为：{}", imagePath);
            // 压缩图片
            final String COMPRESS_IMAGE_SUFFIX = "_compressed.jpg";
            String compressImagePath = rootPath + File.separator + RandomUtil.randomNumbers(5) + COMPRESS_IMAGE_SUFFIX;
            compressImage(imagePath, compressImagePath);
            log.info("图片压缩成功，压缩文件路径为：{}", compressImagePath);
            // 删除原始图片
            FileUtil.del(imagePath);
            return compressImagePath;
        } catch (Exception e) {
            log.error("网页截图失败，错误信息：{}", webUrl, e);
            return null;
        }
    }

    /**
     * 初始化 Chrome 浏览器驱动
     */
    private static WebDriver initChromeDriver(int width, int height) {
        try {
            // 自动管理 ChromeDriver
            WebDriverManager.chromedriver().setup();
            // 配置 Chrome 选项
            ChromeOptions options = new ChromeOptions();
            // 无头模式
            options.addArguments("--headless");
            // 禁用GPU（在某些环境下避免问题）
            options.addArguments("--disable-gpu");
            // 禁用沙盒模式（Docker环境需要）
            options.addArguments("--no-sandbox");
            // 禁用开发者shm使用
            options.addArguments("--disable-dev-shm-usage");
            // 设置窗口大小
            options.addArguments(String.format("--window-size=%d,%d", width, height));
            // 禁用扩展
            options.addArguments("--disable-extensions");
            // 设置用户代理
            options.addArguments("--user-agent=Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36");
            // 创建驱动
            WebDriver driver = new ChromeDriver(options);
            // 设置页面加载超时
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
            // 设置隐式等待
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            return driver;
        } catch (Exception e) {
            log.error("初始化 Chrome 浏览器失败", e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "初始化 Chrome 浏览器失败");
        }
    }

    /**
     * 保存图片到指定文件
     *
     * @param imageBytes 图片字节数组
     * @param fileName   要保存的文件名
     */
    private static void saveImage(byte[] imageBytes, String fileName) {
        try {
            // 使用FileUtil工具类将字节数组写入文件
            FileUtil.writeBytes(imageBytes, fileName);
        } catch (Exception e) {
            // 记录保存失败的错误日志，包含文件名
            log.error("保存截图失败：{}", fileName, e);
            // 抛出业务异常，提示保存截图失败
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "保存截图失败");
        }
    }

    /**
     * 压缩图片的方法
     *
     * @param originImagePath   原始图片路径
     * @param compressImagePath 压缩后的图片保存路径
     */
    private static void compressImage(String originImagePath, String compressImagePath) {
        // 图片压缩质量，设置为0.3，可以在保持图片清晰度的同时有效减小文件大小
        final float COMPRESS_QUALITY = 0.3f;
        try {
            // 使用ImageUtil工具类压缩图片，将原始图片文件压缩并保存到目标路径
            // FileUtil.file()方法用于将字符串路径转换为File对象
            ImgUtil.compress(FileUtil.file(originImagePath), FileUtil.file(compressImagePath), COMPRESS_QUALITY);
        } catch (Exception e) {
            // 记录压缩失败的错误日志，包含原始路径和目标路径
            log.error("压缩图片失败：{} -> {}", originImagePath, compressImagePath, e);
            // 抛出业务异常，提示用户压缩图片失败
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "压缩图片失败");
        }
    }

    /**
     * 等待页面完全加载的方法
     *
     * @param webDriver WebDriver实例，用于控制浏览器
     */
    private static void waitForPageLoad(WebDriver webDriver) {
        try {
            // 创建一个WebDriverWait实例，设置最长等待时间为10秒
            WebDriverWait wait = new WebDriverWait(webDriver, Duration.ofSeconds(10));
            // 使用JavaScript执行器检查文档的加载状态
            // 直到文档状态变为"complete"（表示页面完全加载）才继续执行
            wait.until(driver -> ((JavascriptExecutor) driver)
                    .executeScript("return document.readyState")
                    .equals("complete")
            );
            // 额外等待一段时间
            Thread.sleep(2000);
            log.info("页面加载完成");
        } catch (Exception e) {
            log.error("等待页面加载时出现异常，继续执行截图", e);
        }
    }

}

