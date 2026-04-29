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
import java.time.temporal.ChronoUnit;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * OSS 组件。
 * 统一负责通过 STS 角色换取临时凭证，并按需创建 OSS Client。
 */
@Component
public class AliyunOssComponent {

    private static final Duration CLIENT_REFRESH_SKEW = Duration.ofMinutes(1);

    private final OssProperties ossProperties;
    private final RamRoleArnCredentialProvider stsProvider;
    private volatile OSSClient cachedClient;
    private volatile Instant clientExpiresAt;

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
     * 返回可复用的 OSS Client。
     * Client 会在 STS 凭证即将过期前自动刷新。
     */
    public OSSClient createClient() {
        OSSClient currentClient = cachedClient;
        Instant expiresAt = clientExpiresAt;
        if (currentClient != null && expiresAt != null && Instant.now().isBefore(expiresAt.minus(CLIENT_REFRESH_SKEW))) {
            return currentClient;
        }
        synchronized (this) {
            currentClient = cachedClient;
            expiresAt = clientExpiresAt;
            if (currentClient != null && expiresAt != null && Instant.now().isBefore(expiresAt.minus(CLIENT_REFRESH_SKEW))) {
                return currentClient;
            }
            closeClientQuietly(currentClient);
            CredentialModel credentials = getStsCredentials();
            OSSClient newClient = OSSClient.newBuilder()
                    .region(ossProperties.getRegion())
                    .endpoint(resolveEndpoint())
                    .credentialsProvider(new StaticCredentialsProvider(
                            credentials.getAccessKeyId(),
                            credentials.getAccessKeySecret(),
                            credentials.getSecurityToken()))
                    .build();
            cachedClient = newClient;
            clientExpiresAt = resolveCredentialExpiration(credentials);
            return newClient;
        }
    }

    public String createPresignedGetUrl(String objectKey, Duration expiration) {
        return createPresignedGetUrl(ossProperties.getBucket(), objectKey, expiration);
    }

    public String createPresignedGetUrl(String bucket, String objectKey, Duration expiration) {
        try {
            OSSClient client = createClient();
            String normalizedBucket = StringUtils.hasText(bucket) ? bucket.trim() : ossProperties.getBucket();
            PresignResult result = client.presign(
                    GetObjectRequest.newBuilder()
                            .bucket(normalizedBucket)
                            .key(normalizeObjectKey(normalizedBucket, objectKey))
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
        return doesObjectExist(ossProperties.getBucket(), objectKey);
    }

    public boolean doesObjectExist(String bucket, String objectKey) {
        try {
            OSSClient client = createClient();
            String normalizedBucket = StringUtils.hasText(bucket) ? bucket.trim() : ossProperties.getBucket();
            return client.doesObjectExist(normalizedBucket, normalizeObjectKey(normalizedBucket, objectKey));
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to check OSS object existence", exception);
        }
    }

    public void deleteObject(String objectKey) {
        deleteObject(ossProperties.getBucket(), objectKey);
    }

    public void deleteObject(String bucket, String objectKey) {
        try {
            OSSClient client = createClient();
            String normalizedBucket = StringUtils.hasText(bucket) ? bucket.trim() : ossProperties.getBucket();
            client.deleteObject(DeleteObjectRequest.newBuilder()
                    .bucket(normalizedBucket)
                    .key(normalizeObjectKey(normalizedBucket, objectKey))
                    .build());
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to delete OSS object", exception);
        }
    }

    @PreDestroy
    public void destroy() {
        closeClientQuietly(cachedClient);
        stsProvider.close();
    }

    private Instant resolveCredentialExpiration(CredentialModel credentials) {
        long expiration = credentials.getExpiration();
        if (expiration <= 0) {
            return Instant.now().plus(ossProperties.getDurationSeconds(), ChronoUnit.SECONDS);
        }
        return expiration > 1_000_000_000_000L
                ? Instant.ofEpochMilli(expiration)
                : Instant.ofEpochSecond(expiration);
    }

    private void closeClientQuietly(OSSClient client) {
        if (client == null) {
            return;
        }
        try {
            client.close();
        } catch (Exception ignored) {
        }
    }

    private String resolveEndpoint() {
        if (StringUtils.hasText(ossProperties.getEndpoint())) {
            return ossProperties.getEndpoint();
        }
        return "https://oss-" + ossProperties.getRegion() + ".aliyuncs.com";
    }

    private String normalizeObjectKey(String bucket, String objectKey) {
        if (!StringUtils.hasText(objectKey)) {
            return objectKey;
        }
        String normalized = objectKey.trim();
        int schemeIndex = normalized.indexOf("://");
        if (schemeIndex > 0) {
            int firstSlashAfterHost = normalized.indexOf('/', schemeIndex + 3);
            if (firstSlashAfterHost >= 0 && firstSlashAfterHost + 1 < normalized.length()) {
                normalized = normalized.substring(firstSlashAfterHost + 1);
            }
        }
        while (normalized.startsWith("/")) {
            normalized = normalized.substring(1);
        }
        if (StringUtils.hasText(bucket)) {
            String bucketPrefix = bucket.trim() + "/";
            if (normalized.startsWith(bucketPrefix)) {
                normalized = normalized.substring(bucketPrefix.length());
            }
        }
        return normalized;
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
