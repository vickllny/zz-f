package com.vickllny.zz.app.dto.license;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(name = "LicenseInfoDTO", description = "OCR 或 AI 解析得到的证照结构化信息")
public class LicenseInfoDTO {

    @Schema(description = "证照名称", example = "营业执照")
    private String licenseName;

    @Schema(description = "证照编号", example = "914403003120672200")
    private String licenseNo;

    @Schema(description = "证照类型 ID", example = "1")
    private Long licenseTypeId;

    @Schema(description = "持有人/公司名称", example = "深圳市南方源芯电气有限公司")
    private String holderName;

    @Schema(description = "签发机构", example = "深圳市市场监督管理局")
    private String issuingAuthority;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "签发日期", example = "2024-05-12", type = "string", format = "date")
    private LocalDate issueDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "到期日期", example = "2029-05-11", type = "string", format = "date")
    private LocalDate expireDate;

    @Schema(description = "模型解析补充文本", example = "统一社会信用代码: 914403003120672200")
    private String parsedText;

}
