package com.vickllny.zz.config;

import com.vickllny.zz.app.service.LicenseAiService;
import dev.langchain4j.model.dashscope.QwenChatModel;
import dev.langchain4j.service.AiServices;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class QwenConfig {

    @Bean
    public LicenseAiService licenseAiService(){
        final QwenChatModel model = QwenChatModel.builder()
                .apiKey(System.getenv("DASHSCOPE_API_KEY"))
                .modelName("qwen-plus") // 或 qwen-turbo / qwen-max
                .temperature(0.1f) // 非常重要，降低随机性
                .topP(0.8)
                .maxTokens(512)
                .build();

        return AiServices.builder(LicenseAiService.class)
                .chatLanguageModel(model)
                .build();
    }

}
