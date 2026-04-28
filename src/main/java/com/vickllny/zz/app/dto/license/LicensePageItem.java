package com.vickllny.zz.app.dto.license;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
@Schema(name = "LicensePageItem", description = "证照分页列表项")
public class LicensePageItem {

    @Schema(description = "证照 ID", example = "1001")
    Long id;

    @Schema(description = "证照类型 ID", example = "1")
    Long licenseTypeId;

    @Schema(description = "证照类型名称", example = "营业执照")
    String licenseTypeName;

    @Schema(description = "证照名称", example = "营业执照")
    String licenseName;

    @Schema(description = "到期日期", example = "2026-06-30", type = "string", format = "date")
    LocalDate expireDate;

    @Schema(description = "证照状态：normal/expiring/expired", example = "expiring")
    String status;

    @Schema(description = "距离到期天数，0 或正数表示剩余天数，负数表示已逾期天数", example = "-3")
    Long expireInDays;

    @Schema(description = "持有人/公司名称", example = "深圳市南方源芯电气有限公司")
    String holderName;

    @Schema(description = "封面图临时访问地址，过期时间 3 分钟", example = "https://xxx.oss-cn-shanghai.aliyuncs.com/license/cover.jpg?...")
    String coverImageUrl;
}
