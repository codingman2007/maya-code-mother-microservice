package com.ai.mayaaicodeai.ai.config;

import dev.langchain4j.community.store.memory.chat.redis.RedisChatMemoryStore;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * redis的持久化对话记忆
 * @author 小曾
 * @version 1.0
 * @className RedisChatMemoryStoreConfig
 * @since 1.0
 */
@Configuration
@ConfigurationProperties(prefix = "spring.data.redis")
@Data
public class RedisChatMemoryStoreConfig {

    private String host;

    private int port;

    private String password;

    private long ttl;

    @Bean
    public RedisChatMemoryStore redisChatMemoryStore() {
        return RedisChatMemoryStore.builder()
                .ttl(ttl)
                .host(host)
//                .user(username)，密码不为为空要写
                .password(password)
                .port(port)
                .build();
    }

}
