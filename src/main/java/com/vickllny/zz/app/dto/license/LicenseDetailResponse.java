package com.vickllny.zz.app.dto.license;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.util.List;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
@Schema(name = "LicenseDetailResponse", description = "证照详情响应")
public class LicenseDetailResponse {

    @Schema(description = "证照 ID", example = "2001")
    Long id;

    @Schema(description = "证照类型 ID", example = "1")
    Long licenseTypeId;

    @Schema(description = "证照类型名称", example = "营业执照")
    String licenseTypeName;

    @Schema(description = "证照名称", example = "营业执照")
    String licenseName;

    @Schema(description = "证照编号", example = "914403003120672200")
    String licenseNo;

    @Schema(description = "持有人或单位名称", example = "深圳市南方源芯电气有限公司")
    String holderName;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "签发日期，格式 yyyy-MM-dd", example = "2024-05-12", type = "string", format = "date")
    LocalDate issueDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "到期日期，格式 yyyy-MM-dd", example = "2029-05-11", type = "string", format = "date")
    LocalDate expireDate;

    @Schema(description = "证照状态", example = "normal")
    String status;

    @Schema(description = "距离到期天数，0 或正数表示剩余天数，负数表示已逾期天数", example = "-3")
    Long expireInDays;

    @Schema(description = "备注", example = "门店主证照")
    String remark;

    @Schema(description = "提醒时间，返回提前提醒天数列表", example = "[90,30,7]")
    List<Integer> reminderDays;

    @Schema(description = "封面图临时访问地址", example = "https://xxx.oss-cn-shanghai.aliyuncs.com/license/upload/user_1/a.jpg?...")
    String coverImageUrl;
}
