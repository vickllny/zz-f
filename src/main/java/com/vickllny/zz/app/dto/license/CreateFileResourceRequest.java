package com.vickllny.zz.app.dto.license;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(name = "CreateFileResourceRequest", description = "登记已上传文件资源请求")
public class CreateFileResourceRequest {

    @NotBlank(message = "fileKey不能为空")
    @Schema(description = "OSS 文件 Key", requiredMode = Schema.RequiredMode.REQUIRED, example = "license/upload/user_1/20260428/abc123.jpg")
    private String fileKey;

    @NotBlank(message = "fileHash不能为空")
    @Schema(description = "文件 SHA-256 哈希", requiredMode = Schema.RequiredMode.REQUIRED, example = "9b1f7c8e4d5a0b1c1234567890abcdef1234567890abcdef1234567890abcdef")
    private String fileHash;

    @NotBlank(message = "fileName不能为空")
    @Schema(description = "原始文件名", requiredMode = Schema.RequiredMode.REQUIRED, example = "license.jpg")
    private String fileName;

    @NotNull(message = "fileSize不能为空")
    @Schema(description = "文件大小，单位 byte", requiredMode = Schema.RequiredMode.REQUIRED, example = "245678")
    private Long fileSize;

    @NotBlank(message = "mimeType不能为空")
    @Schema(description = "文件 MIME 类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "image/jpeg")
    private String mimeType;

    @NotBlank(message = "bucket不能为空")
    @Schema(description = "OSS Bucket", requiredMode = Schema.RequiredMode.REQUIRED, example = "vickllny-zz")
    private String bucket;
}
