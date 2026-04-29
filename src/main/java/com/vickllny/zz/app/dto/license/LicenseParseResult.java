package com.vickllny.zz.app.dto.license;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(name = "LicenseParseResult", description = "大模型解析出的证照字段")
public class LicenseParseResult {

    @Schema(description = "证照编号", example = "914403003120672200")
    private String licenseNo;

    @Schema(description = "证照类型名称", example = "营业执照")
    private String licenseTypeName;

    @Schema(description = "持有人/公司名称", example = "深圳市南方源芯电气有限公司")
    private String holderName;

    @Schema(description = "发证机关", example = "深圳市市场监督管理局")
    private String issuingAuthority;

    @Schema(description = "签发日期，格式 yyyy-MM-dd", example = "2024-05-12")
    private String issueDate;

    @Schema(description = "到期日期，格式 yyyy-MM-dd 或 null", example = "2029-05-11")
    private String expireDate;

    @Schema(description = "识别出的补充键值文本", example = "名称: 深圳市南方源芯电气有限公司")
    private String parsedText;

    @Schema(description = "描述文档的证照类型，例如营业执照、食品经营许可证、健康证等等", example = "食品经营许可证")
    private String licenseName;
}
