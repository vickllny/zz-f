package com.vickllny.zz.app.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 阿里云 OSS 配置。
 */
@Data
@ConfigurationProperties(prefix = "aliyun.oss")
public class OssProperties {

    /**
     * OSS 所在地域，例如 cn-shanghai。
     */
    private String region = "cn-shanghai";

    /**
     * OSS 访问端点。未配置时按地域自动拼接。
     */
    private String endpoint;

    /**
     * 默认 Bucket。
     */
    private String bucket;

    /**
     * 目标 RAM 角色 ARN，用于 STS AssumeRole。
     */
    private String roleArn;

    /**
     * STS 会话名。
     */
    private String roleSessionName = "zz-oss-session";

    /**
     * 临时凭证有效期，单位秒。
     */
    private int durationSeconds = 900;
}
