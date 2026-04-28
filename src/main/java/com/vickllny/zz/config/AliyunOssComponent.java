package com.vickllny.zz.config;

import com.aliyun.credentials.models.CredentialModel;
import com.aliyun.credentials.provider.RamRoleArnCredentialProvider;
import com.aliyun.sdk.service.oss2.OSSClient;
import com.aliyun.sdk.service.oss2.PresignOptions;
import com.aliyun.sdk.service.oss2.credentials.StaticCredentialsProvider;
import com.aliyun.sdk.service.oss2.models.DeleteObjectRequest;
import com.aliyun.sdk.service.oss2.models.GetObjectRequest;
import com.aliyun.sdk.service.oss2.models.PresignResult;
import com.vickllny.zz.app.properties.OssProperties;
import jakarta.annotation.PreDestroy;
import java.time.Duration;
import java.time.Instant;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * OSS 组件。
 * 统一负责通过 STS 角色换取临时凭证，并按需创建 OSS Client。
 */
@Component
public class AliyunOssComponent {

    private final OssProperties ossProperties;
    private final RamRoleArnCredentialProvider stsProvider;

    public AliyunOssComponent(OssProperties ossProperties) {
        this.ossProperties = ossProperties;
        this.stsProvider = RamRoleArnCredentialProvider.builder()
                .accessKeyId(readRequiredEnv("ALIBABA_CLOUD_ACCESS_KEY_ID"))
                .accessKeySecret(readRequiredEnv("ALIBABA_CLOUD_ACCESS_KEY_SECRET"))
                .roleArn(readRequiredEnv("ALIYUN_OSS_STS_ROLE_ARN"))
                .roleSessionName(ossProperties.getRoleSessionName())
                .stsRegionId(ossProperties.getRegion())
                .durationSeconds(ossProperties.getDurationSeconds())
                .build();
    }

    /**
     * 获取当前配置的默认 Bucket。
     */
    public String getBucket() {
        return ossProperties.getBucket();
    }

    /**
     * 获取一份最新的 STS 临时凭证。
     */
    public CredentialModel getStsCredentials() {
        return stsProvider.getCredentials();
    }

    /**
     * 创建一个带临时凭证的 OSS Client。
     * 调用方使用完后应主动关闭。
     */
    public OSSClient createClient() {
        CredentialModel credentials = getStsCredentials();
        return OSSClient.newBuilder()
                .region(ossProperties.getRegion())
                .endpoint(resolveEndpoint())
                .credentialsProvider(new StaticCredentialsProvider(
                        credentials.getAccessKeyId(),
                        credentials.getAccessKeySecret(),
                        credentials.getSecurityToken()))
                .build();
    }

    public String createPresignedGetUrl(String objectKey, Duration expiration) {
        try (OSSClient client = createClient()) {
            PresignResult result = client.presign(
                    GetObjectRequest.newBuilder()
                            .bucket(ossProperties.getBucket())
                            .key(objectKey)
                            .build(),
                    PresignOptions.newBuilder()
                            .expiration(Instant.now().plus(expiration))
                            .build()
            );
            return result.url();
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to create OSS presigned url", exception);
        }
    }

    public boolean doesObjectExist(String objectKey) {
        try (OSSClient client = createClient()) {
            return client.doesObjectExist(ossProperties.getBucket(), objectKey);
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to check OSS object existence", exception);
        }
    }

    public void deleteObject(String objectKey) {
        try (OSSClient client = createClient()) {
            client.deleteObject(DeleteObjectRequest.newBuilder()
                    .bucket(ossProperties.getBucket())
                    .key(objectKey)
                    .build());
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to delete OSS object", exception);
        }
    }

    @PreDestroy
    public void destroy() {
        stsProvider.close();
    }

    private String resolveEndpoint() {
        if (StringUtils.hasText(ossProperties.getEndpoint())) {
            return ossProperties.getEndpoint();
        }
        return "https://oss-" + ossProperties.getRegion() + ".aliyuncs.com";
    }

    private static String readRequiredEnv(String key) {
        return requireText(System.getenv(key), "env " + key);
    }

    private static String requireText(String value, String name) {
        if (!StringUtils.hasText(value)) {
            throw new IllegalStateException("Missing required config: " + name);
        }
        return value.trim();
    }
}
