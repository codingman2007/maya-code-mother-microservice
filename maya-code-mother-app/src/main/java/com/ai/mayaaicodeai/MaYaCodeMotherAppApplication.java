package com.ai.mayaaicodeai;

import dev.langchain4j.community.store.embedding.redis.spring.RedisEmbeddingStoreAutoConfiguration;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/**
 * @author 小曾
 * @version 1.0
 * @className MaYaCodeMotherAppApplication
 * @since 1.0
 */
@SpringBootApplication(exclude = {RedisEmbeddingStoreAutoConfiguration.class})
@MapperScan("com.ai.mayaaicodeai.mapper")
@EnableCaching
public class MaYaCodeMotherAppApplication {
    public static void main(String[] args) {
        SpringApplication.run(MaYaCodeMotherAppApplication.class, args);
    }
}
