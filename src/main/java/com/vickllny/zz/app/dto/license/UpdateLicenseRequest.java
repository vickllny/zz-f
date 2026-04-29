package com.vickllny.zz.app.dto.license;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(name = "UpdateLicenseRequest", description = "更新证照请求")
public class UpdateLicenseRequest extends CreateLicenseRequest {

    @NotNull(message = "id不能为空")
    @Schema(description = "证照 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "2001")
    private Long id;
}
