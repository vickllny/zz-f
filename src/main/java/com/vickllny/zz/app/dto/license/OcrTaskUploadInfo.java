package com.vickllny.zz.app.dto.license;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(name = "OcrTaskUploadInfo", description = "OCR 文件直传 OSS 所需的临时凭证信息")
public class OcrTaskUploadInfo {

    @Schema(description = "OSS Bucket", example = "vickllny-zz")
    private String bucket;

    @Schema(description = "OSS 区域", example = "cn-shanghai")
    private String region;

    @Schema(description = "OSS Endpoint", example = "https://oss-cn-shanghai.aliyuncs.com")
    private String endpoint;

    @Schema(description = "OSS 文件 Key", example = "license/ocr/user_1/20260426/ocr_20260426_abc123.jpg")
    private String fileKey;

    @Schema(description = "STS 临时 AccessKeyId", example = "STS.xxxxxx")
    private String accessKeyId;

    @Schema(description = "STS 临时 AccessKeySecret", example = "xxxxxx")
    private String accessKeySecret;

    @Schema(description = "STS 安全令牌", example = "xxxxxx")
    private String securityToken;

    @Schema(description = "凭证过期时间", example = "2026-04-28T12:00:00Z")
    private String expiration;
}
