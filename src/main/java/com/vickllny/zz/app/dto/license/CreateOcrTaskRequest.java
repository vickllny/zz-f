package com.vickllny.zz.app.dto.license;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(name = "CreateOcrTaskRequest", description = "基于文件资源创建 OCR 识别任务请求")
public class CreateOcrTaskRequest {

    @NotNull(message = "fileResourceId不能为空")
    @Schema(description = "文件资源 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "3001")
    private Long fileResourceId;
}
