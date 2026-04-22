package com.ai.mayaaicodeuser;

import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * @author 小曾
 * @version 1.0
 * @className MaYaCodeMotherUserApplication
 * @since 1.0
 */
@SpringBootApplication(scanBasePackages = {
        "com.ai"
})
@EnableDubbo
@MapperScan("com.ai.mayaaicodeuser.mapper")
@ComponentScan("com.ai")
//@EnableDubbo
public class MaYaCodeMotherUserApplication {
    public static void main(String[] args) {
        SpringApplication.run(MaYaCodeMotherUserApplication.class, args);
    }

}
