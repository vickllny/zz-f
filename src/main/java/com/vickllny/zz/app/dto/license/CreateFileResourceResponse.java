package com.vickllny.zz.app.dto.license;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(name = "CreateFileResourceResponse", description = "登记文件资源响应")
public class CreateFileResourceResponse {

    @Schema(description = "文件资源 ID", example = "3001")
    private Long fileResourceId;

    @Schema(description = "OSS 文件 Key", example = "license/upload/user_1/20260428/abc123.jpg")
    private String fileKey;

    @Schema(description = "文件 SHA-256 哈希", example = "9b1f7c8e4d5a0b1c1234567890abcdef1234567890abcdef1234567890abcdef")
    private String fileHash;

    @Schema(description = "资源状态", example = "TEMP")
    private String status;
}
