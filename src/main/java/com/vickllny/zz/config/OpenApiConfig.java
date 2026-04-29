package com.vickllny.zz.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI appOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("ZZ App API")
                        .description("店铺续证提醒助手 App 端接口文档")
                        .version("v1")
                        .contact(new Contact().name("ZZ Backend")))
                .externalDocs(new ExternalDocumentation()
                        .description("License OCR API Design")
                        .url("/swagger-ui.html"));
    }
}
