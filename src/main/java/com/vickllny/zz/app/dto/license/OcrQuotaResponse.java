package com.vickllny.zz.app.dto.license;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(name = "OcrQuotaResponse", description = "OCR 额度查询响应")
public class OcrQuotaResponse {

    @Schema(description = "当前套餐编码", example = "FREE")
    private String planCode;

    @Schema(description = "每日识别额度", example = "5")
    private Integer dailyLimit;

    @Schema(description = "今日已使用次数", example = "2")
    private Long usedToday;

    @Schema(description = "今日剩余次数", example = "3")
    private Long remainingToday;

    @Schema(description = "额度重置时间", example = "2026-04-29 00:00:00")
    private String resetTime;
}
