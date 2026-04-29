package com.vickllny.zz.app.dto.license;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(name = "LicensePageQuery", description = "证照分页查询参数")
public class LicensePageQuery {

    @Schema(description = "页码，默认 1", example = "1", defaultValue = "1")
    private Long current = 1L;

    @Schema(description = "每页条数，默认 10", example = "10", defaultValue = "10")
    private Long size = 10L;

    @Schema(description = "关键字，模糊搜索证照名称和证照编号", example = "营业执照")
    private String keyword;

    @Schema(description = "证照类型 ID", example = "1")
    private Long licenseTypeId;
}
