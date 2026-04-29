package com.vickllny.zz.app.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.PageDTO;
import com.vickllny.zz.app.service.AppLicenseService;
import com.vickllny.zz.app.dto.license.CreateFileResourceRequest;
import com.vickllny.zz.app.dto.license.CreateFileResourceResponse;
import com.vickllny.zz.app.dto.license.CreateLicenseRequest;
import com.vickllny.zz.app.dto.license.CreateLicenseResponse;
import com.vickllny.zz.app.dto.license.CreateOcrTaskRequest;
import com.vickllny.zz.app.dto.license.FileUploadTokenRequest;
import com.vickllny.zz.app.dto.license.FileUploadTokenResponse;
import com.vickllny.zz.app.dto.license.LicenseDetailResponse;
import com.vickllny.zz.app.dto.license.LicensePageItem;
import com.vickllny.zz.app.dto.license.LicensePageQuery;
import com.vickllny.zz.app.dto.license.NotifyOcrUploadedRequest;
import com.vickllny.zz.app.dto.license.OcrQuotaResponse;
import com.vickllny.zz.app.dto.license.OcrTaskResponse;
import com.vickllny.zz.app.dto.license.UpdateLicenseRequest;
import com.vickllny.zz.dto.KV;
import com.vickllny.zz.dto.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * App 端证照接口。
 */
@Tag(name = "App License", description = "App 端证照与 OCR 相关接口")
@RestController
@RequestMapping("/app/api/v1/license")
@RequiredArgsConstructor
public class AppLicenseController {

    private final AppLicenseService appLicenseService;

    @Operation(summary = "查询证照类型列表", description = "返回 App 端可选的证照类型枚举")
    @GetMapping("/types")
    public Result<List<KV<Long, String>>> types() {
        return Result.ok(appLicenseService.listLicenseTypes());
    }

    @Operation(summary = "查询提醒天数选项", description = "返回创建证照时可选的提前提醒天数")
    @GetMapping("/advance-reminder-days")
    public Result<List<KV<Integer, String>>> advanceReminderDays() {
        return Result.ok(appLicenseService.advanceReminderDays());
    }

    @Operation(summary = "查询证照详情", description = "根据证照 ID 查询证照基本信息和封面图地址")
    @GetMapping("/{id}")
    public Result<LicenseDetailResponse> detail(
            @Parameter(description = "证照 ID", required = true)
            @PathVariable Long id) {
        return Result.ok(appLicenseService.getLicenseDetail(id));
    }

    @Operation(summary = "分页查询证照", description = "按当前登录用户分页查询证照，支持关键字和证照类型筛选")
    @GetMapping("/page")
    public Result<PageDTO<LicensePageItem>> page(@ParameterObject LicensePageQuery query) {
        return Result.ok(appLicenseService.pageLicenses(query));
    }

    @Operation(summary = "创建文件上传凭证", description = "生成 OSS STS 临时上传凭证，不创建证照，也不创建 OCR 任务")
    @PostMapping("/files/upload-token")
    public Result<FileUploadTokenResponse> createUploadToken(@Valid @RequestBody FileUploadTokenRequest request) {
        return Result.ok(appLicenseService.createUploadToken(request));
    }

    @Operation(summary = "登记文件资源", description = "App 上传 OSS 成功后登记 file_resource，并返回 fileResourceId")
    @PostMapping("/files")
    public Result<CreateFileResourceResponse> createFileResource(@Valid @RequestBody CreateFileResourceRequest request) {
        return Result.ok(appLicenseService.createFileResource(request));
    }

    @Operation(summary = "创建 OCR 识别任务", description = "基于 fileResourceId 创建证照 OCR 识别任务，命中缓存时直接返回识别结果")
    @PostMapping("/ocr/tasks")
    public Result<OcrTaskResponse> createOcrTask(@Valid @RequestBody CreateOcrTaskRequest request) {
        return Result.ok(appLicenseService.createOcrTask(request));
    }

    @Deprecated
    @Operation(summary = "通知 OCR 文件上传完成", description = "App 直传 OSS 成功后，通知后端开始或继续处理 OCR 任务")
    @PostMapping("/ocr/tasks/{taskId}/uploaded")
    public Result<OcrTaskResponse> notifyUploaded(
                                                  @Parameter(description = "OCR 任务 ID", required = true)
                                                  @PathVariable String taskId,
                                                  @Valid @RequestBody NotifyOcrUploadedRequest request) {
        return Result.ok(appLicenseService.notifyUploaded(taskId, request));
    }

    @Operation(summary = "查询 OCR 任务状态", description = "轮询 OCR 任务处理状态和识别结果")
    @GetMapping("/ocr/tasks/{taskId}")
    public Result<OcrTaskResponse> getOcrTask(
            @Parameter(description = "OCR 任务 ID", required = true)
            @PathVariable String taskId) {
        return Result.ok(appLicenseService.getOcrTask(taskId));
    }

    @Operation(summary = "取消 OCR 任务", description = "取消尚未开始处理的 OCR 任务")
    @PostMapping("/ocr/tasks/{taskId}/cancel")
    public Result<OcrTaskResponse> cancelOcrTask(
            @Parameter(description = "OCR 任务 ID", required = true)
            @PathVariable String taskId) {
        return Result.ok(appLicenseService.cancelOcrTask(taskId));
    }

    @Operation(summary = "查询 OCR 额度", description = "查询当前用户今日 OCR 识别额度与剩余额度")
    @GetMapping("/ocr/quota")
    public Result<OcrQuotaResponse> quota() {
        return Result.ok(appLicenseService.getOcrQuota());
    }

    @Operation(summary = "创建证照", description = "用户确认识别结果后，正式保存一条证照记录")
    @PostMapping
    public Result<CreateLicenseResponse> createLicense(@Valid @RequestBody CreateLicenseRequest request) {
        return Result.ok(appLicenseService.createLicense(request));
    }

    @Operation(summary = "更新证照", description = "根据证照 ID 更新一条证照记录，并支持绑定多个 OCR 任务")
    @PutMapping
    public Result<CreateLicenseResponse> updateLicense(@Valid @RequestBody UpdateLicenseRequest request) {
        return Result.ok(appLicenseService.updateLicense(request));
    }

    @Operation(summary = "删除证照", description = "根据证照 ID 逻辑删除证照，并物理删除提醒规则和提醒任务")
    @DeleteMapping("/{id}")
    public Result<Void> deleteLicense(
            @Parameter(description = "证照 ID", required = true)
            @PathVariable Long id) {
        appLicenseService.deleteLicense(id);
        return Result.ok();
    }

    @Operation(summary = "恢复证照", description = "恢复已删除证照，并按原提醒配置重建提醒规则和提醒任务")
    @PostMapping("/{id}/restore")
    public Result<Void> restoreLicense(
            @Parameter(description = "证照 ID", required = true)
            @PathVariable Long id) {
        appLicenseService.restoreLicense(id);
        return Result.ok();
    }
}
