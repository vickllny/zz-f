package com.vickllny.zz.app.dto.license;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;
import lombok.Data;

@Data
@Schema(name = "CreateLicenseRequest", description = "创建证照请求")
public class CreateLicenseRequest {

    @Schema(description = "店铺 ID", example = "1001")
    private Long shopId;

    @Schema(description = "OCR 任务 ID", example = "ocr_20260426_abc123")
    private String ocrTaskId;

    @NotNull(message = "licenseTypeId不能为空")
    @Schema(description = "证照类型 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long licenseTypeId;

    @NotBlank(message = "licenseName不能为空")
    @Schema(description = "证照名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "营业执照")
    private String licenseName;

    @Schema(description = "证照编号", example = "914403003120672200")
    private String licenseNo;

    @Schema(description = "持有人或单位名称", example = "深圳市南方源芯电气有限公司")
    private String holderName;

    @Schema(description = "发证机关", example = "深圳市市场监督管理局")
    private String issuingAuthority;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "签发日期，格式 yyyy-MM-dd", example = "2024-05-12", type = "string", format = "date")
    private LocalDate issueDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "到期日期，格式 yyyy-MM-dd", example = "2029-05-11", type = "string", format = "date")
    private LocalDate expireDate;

    @Schema(description = "备注", example = "门店主证照")
    private String remark;

    @NotEmpty(message = "fileResourceIds不能为空")
    @ArraySchema(schema = @Schema(description = "已上传文件资源 ID", example = "3001"))
    private List<Long> fileResourceIds;

    @Schema(description = "封面文件资源 ID", example = "3001")
    private Long coverFileResourceId;

    @ArraySchema(schema = @Schema(description = "提前提醒天数", example = "30"))
    private List<Integer> reminderDays;
}
