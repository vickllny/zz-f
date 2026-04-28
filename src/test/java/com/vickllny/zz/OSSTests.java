package com.vickllny.zz;

import com.aliyun.credentials.models.CredentialModel;
import com.aliyun.credentials.provider.RamRoleArnCredentialProvider;
import com.aliyun.sdk.service.oss2.OSSClient;
import com.aliyun.sdk.service.oss2.credentials.StaticCredentialsProvider;
import com.aliyun.sdk.service.oss2.exceptions.ServiceException;
import com.aliyun.sdk.service.oss2.models.DeleteObjectRequest;
import com.aliyun.sdk.service.oss2.models.PutObjectRequest;
import com.aliyun.sdk.service.oss2.models.PutObjectResult;
import com.aliyun.sdk.service.oss2.transport.BinaryData;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

public class OSSTests {

    @Test
    public void test() throws Exception {
        String accessKeyId = System.getenv("ALIBABA_CLOUD_ACCESS_KEY_ID");
        String accessKeySecret = System.getenv("ALIBABA_CLOUD_ACCESS_KEY_SECRET");
        String roleArn = System.getenv("ALIYUN_OSS_STS_ROLE_ARN");
        String bucket = "vickllny-zz";
        String region = readEnv("ALIYUN_OSS_REGION", "cn-shanghai");
        String endpoint = readEnv("ALIYUN_OSS_ENDPOINT", "https://oss-" + region + ".aliyuncs.com");

        assumeTrue(isNotBlank(accessKeyId), "Missing env ALIBABA_CLOUD_ACCESS_KEY_ID");
        assumeTrue(isNotBlank(accessKeySecret), "Missing env ALIBABA_CLOUD_ACCESS_KEY_SECRET");
        assumeTrue(isNotBlank(roleArn), "Missing env ALIYUN_OSS_STS_ROLE_ARN");

        String objectKey = "sts-test/" + Instant.now().toEpochMilli() + "-" + UUID.randomUUID() + ".png";
        String sessionPolicy = """
                {
                  "Version": "1",
                  "Statement": [
                    {
                      "Effect": "Allow",
                      "Action": [
                        "oss:PutObject"
                      ],
                      "Resource": [
                        "acs:oss:*:*:%s/%s"
                      ]
                    }
                  ]
                }
                """.formatted(bucket, objectKey);

        CredentialModel stsCredentials;
        try (RamRoleArnCredentialProvider stsProvider = RamRoleArnCredentialProvider.builder()
                .accessKeyId(accessKeyId)
                .accessKeySecret(accessKeySecret)
                .roleArn(roleArn)
                .roleSessionName("oss-upload-test")
                .policy(sessionPolicy)
                .stsRegionId(region)
                .durationSeconds(900)
                .build()) {
            stsCredentials = stsProvider.getCredentials();
        }

        assertNotNull(stsCredentials, "STS credentials should not be null");
        assertNotNull(stsCredentials.getAccessKeyId(), "STS accessKeyId should not be null");
        assertNotNull(stsCredentials.getAccessKeySecret(), "STS accessKeySecret should not be null");
        assertNotNull(stsCredentials.getSecurityToken(), "STS securityToken should not be null");

        byte[] pngBytes = Base64.getDecoder().decode(
                "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAusB9pJk0xkAAAAASUVORK5CYII=");

        try (OSSClient client = OSSClient.newBuilder()
                .region(region)
                .endpoint(endpoint)
                .credentialsProvider(new StaticCredentialsProvider(
                        stsCredentials.getAccessKeyId(),
                        stsCredentials.getAccessKeySecret(),
                        stsCredentials.getSecurityToken()))
                .connectTimeout(Duration.ofSeconds(10))
                .readWriteTimeout(Duration.ofSeconds(30))
                .build()) {
            PutObjectRequest putRequest = PutObjectRequest.newBuilder()
                    .bucket(bucket)
                    .key(objectKey)
                    .contentType("image/png")
                    .body(BinaryData.fromBytes(pngBytes))
                    .build();

            PutObjectResult putResult = client.putObject(putRequest);
            assertNotNull(putResult, "putObject result should not be null");
            assertNotNull(putResult.eTag(), "Uploaded object eTag should not be null");

            ServiceException deleteException = assertThrows(ServiceException.class, () ->
                    client.deleteObject(DeleteObjectRequest.newBuilder()
                            .bucket(bucket)
                            .key(objectKey)
                            .build()));

            assertEquals(403, deleteException.statusCode());
            assertEquals("AccessDenied", deleteException.errorCode());
        }
    }

    private static String readEnv(String key, String defaultValue) {
        String value = System.getenv(key);
        return isNotBlank(value) ? value : defaultValue;
    }

    private static boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
