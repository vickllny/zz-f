package com.vickllny.zz.app.dto.license;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(name = "CreateLicenseResponse", description = "创建证照响应")
public class CreateLicenseResponse {

    @Schema(description = "证照 ID", example = "2001")
    private Long licenseId;

    @Schema(description = "证照状态", example = "normal")
    private String status;

    @Schema(description = "风险等级", example = "low")
    private String riskLevel;
}
