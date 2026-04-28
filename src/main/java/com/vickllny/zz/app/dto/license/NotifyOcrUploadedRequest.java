package com.vickllny.zz.app.dto.license;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(name = "NotifyOcrUploadedRequest", description = "通知 OCR 文件上传完成请求")
public class NotifyOcrUploadedRequest {

    @NotBlank(message = "fileKey不能为空")
    @Schema(description = "OSS 文件 Key", requiredMode = Schema.RequiredMode.REQUIRED, example = "license/ocr/user_1/20260426/ocr_20260426_abc123.jpg")
    private String fileKey;

    @NotBlank(message = "fileHash不能为空")
    @Schema(description = "文件 SHA-256 哈希", requiredMode = Schema.RequiredMode.REQUIRED, example = "9b1f7c8e4d5a0b1c1234567890abcdef1234567890abcdef1234567890abcdef")
    private String fileHash;
}
