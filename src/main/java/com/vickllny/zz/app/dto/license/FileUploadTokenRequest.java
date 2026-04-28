package com.vickllny.zz.app.dto.license;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(name = "FileUploadTokenRequest", description = "创建文件上传凭证请求")
public class FileUploadTokenRequest {

    @NotBlank(message = "文件名不能为空")
    @Schema(description = "原始文件名", requiredMode = Schema.RequiredMode.REQUIRED, example = "license.jpg")
    private String fileName;

    @NotNull(message = "文件大小不能为空")
    @Schema(description = "文件大小，单位 byte", requiredMode = Schema.RequiredMode.REQUIRED, example = "245678")
    private Long fileSize;

    @NotBlank(message = "文件类型不能为空")
    @Schema(description = "文件 MIME 类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "image/jpeg")
    private String mimeType;

    @NotBlank(message = "文件哈希不能为空")
    @Schema(description = "文件 SHA-256 哈希", requiredMode = Schema.RequiredMode.REQUIRED, example = "9b1f7c8e4d5a0b1c1234567890abcdef1234567890abcdef1234567890abcdef")
    private String fileHash;
}
