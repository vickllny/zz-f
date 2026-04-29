package com.vickllny.zz.config;

import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class MybatisPlusJacksonConfig {

    private final ObjectMapper objectMapper;

    @PostConstruct
    public void configureJacksonTypeHandler() {
        JacksonTypeHandler.setObjectMapper(objectMapper);
    }
}
