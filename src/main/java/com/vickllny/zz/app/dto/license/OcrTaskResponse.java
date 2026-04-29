package com.vickllny.zz.app.dto.license;

import com.fasterxml.jackson.databind.JsonNode;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(name = "OcrTaskResponse", description = "OCR 任务状态响应")
public class OcrTaskResponse {

    @Schema(description = "OCR 任务 ID", example = "ocr_20260426_abc123")
    private String taskId;

    @Schema(description = "任务状态编码，按二进制位从低到高递增", example = "16")
    private Integer status;

    @Schema(description = "是否命中缓存", example = "true")
    private Boolean fromCache;

    @Schema(description = "是否需要上传文件", example = "false")
    private Boolean needUpload;

    @Schema(description = "任务提示信息", example = "正在识别证照信息，请稍候")
    private String message;

    @Schema(description = "失败原因", example = "证照图片不清晰，请重新拍摄")
    private String failReason;

    @Schema(description = "识别结果 JSON")
    private JsonNode result;

    @Schema(description = "上传所需的 OSS STS 临时信息")
    private OcrTaskUploadInfo upload;
}
