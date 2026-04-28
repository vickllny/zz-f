package com.vickllny.zz.config;

import com.aliyun.auth.credentials.provider.EnvironmentVariableCredentialProvider;
import com.aliyun.sdk.service.ocr_api20210707.AsyncClient;
import com.vickllny.zz.app.properties.OssProperties;
import darabonba.core.client.ClientOverrideConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@Configuration
@EnableConfigurationProperties(OssProperties.class)
public class AliyuncsConfig {

    /**
     * OCR 客户端，使用环境变量中的阿里云 AK/SK。
     */
    @Bean
    public AsyncClient ocrClient() {
        EnvironmentVariableCredentialProvider provider = EnvironmentVariableCredentialProvider.create();

        return AsyncClient.builder()
                .credentialsProvider(provider)
                .overrideConfiguration(
                        ClientOverrideConfiguration.create()
                                .setEndpointOverride("ocr-api.cn-hangzhou.aliyuncs.com")
                )
                .build();
    }
}
