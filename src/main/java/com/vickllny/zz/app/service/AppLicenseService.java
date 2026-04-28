package com.vickllny.zz.app.service;

import com.aliyun.credentials.models.CredentialModel;
import com.baomidou.mybatisplus.extension.plugins.pagination.PageDTO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vickllny.zz.app.domain.AppUser;
import com.vickllny.zz.app.domain.FileResource;
import com.vickllny.zz.app.domain.License;
import com.vickllny.zz.app.domain.LicenseFile;
import com.vickllny.zz.app.domain.LicenseOcrRecord;
import com.vickllny.zz.app.domain.MembershipPlan;
import com.vickllny.zz.app.domain.OcrResultCache;
import com.vickllny.zz.app.domain.OcrTask;
import com.vickllny.zz.app.domain.ReminderRule;
import com.vickllny.zz.app.domain.ReminderTask;
import com.vickllny.zz.app.domain.Shop;
import com.vickllny.zz.app.domain.UserMembership;
import com.vickllny.zz.app.domain.enums.AdvanceReminderDays;
import com.vickllny.zz.app.domain.enums.AppLicenseType;
import com.vickllny.zz.app.domain.enums.FileType;
import com.vickllny.zz.app.domain.enums.LicenseStatus;
import com.vickllny.zz.app.domain.enums.OcrRecordStatus;
import com.vickllny.zz.app.domain.enums.ReminderTaskStatus;
import com.vickllny.zz.app.domain.enums.ReminderType;
import com.vickllny.zz.app.domain.enums.RiskLevel;
import com.vickllny.zz.app.domain.enums.YesNoStatus;
import com.vickllny.zz.app.dto.license.CreateFileResourceRequest;
import com.vickllny.zz.app.dto.license.CreateFileResourceResponse;
import com.vickllny.zz.app.dto.license.CreateLicenseRequest;
import com.vickllny.zz.app.dto.license.CreateLicenseResponse;
import com.vickllny.zz.app.dto.license.CreateOcrTaskRequest;
import com.vickllny.zz.app.dto.license.FileUploadTokenRequest;
import com.vickllny.zz.app.dto.license.FileUploadTokenResponse;
import com.vickllny.zz.app.dto.license.LicensePageItem;
import com.vickllny.zz.app.dto.license.LicensePageQuery;
import com.vickllny.zz.app.dto.license.NotifyOcrUploadedRequest;
import com.vickllny.zz.app.dto.license.OcrQuotaResponse;
import com.vickllny.zz.app.dto.license.OcrTaskResponse;
import com.vickllny.zz.app.exception.BizException;
import com.vickllny.zz.app.exception.ErrorCode;
import com.vickllny.zz.app.properties.OssProperties;
import com.vickllny.zz.app.security.UserContextHolder;
import com.vickllny.zz.config.AliyunOssComponent;
import com.vickllny.zz.dto.KV;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class AppLicenseService {

    private static final long MAX_FILE_SIZE = 10L * 1024 * 1024;
    private static final int MAX_PENDING_TASKS = 10;
    private static final int MAX_TEMP_FILE_RESOURCES = 50;
    private static final String STATUS_CREATED = "CREATED";
    private static final String STATUS_UPLOADED = "UPLOADED";
    private static final String STATUS_QUEUED = "QUEUED";
    private static final String STATUS_PROCESSING = "PROCESSING";
    private static final String STATUS_SUCCESS = "SUCCESS";
    private static final String STATUS_FAILED = "FAILED";
    private static final String STATUS_FAILED_UPLOAD = "FAILED_UPLOAD";
    private static final String STATUS_CANCELLED = "CANCELLED";
    private static final String AI_RECOGNIZE = "AI_RECOGNIZE";
    private static final String FILE_STATUS_TEMP = "TEMP";
    private static final String FILE_STATUS_USED = "USED";
    private static final String FILE_STATUS_DELETED = "DELETED";
    private static final String FILE_BIZ_LICENSE = "LICENSE";
    private static final String FILE_BIZ_TEMP = "TEMP";
    public static final String OCR_TASK_STREAM_KEY = "stream:license:ocr:task";
    private static final DateTimeFormatter TASK_DATE = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final DateTimeFormatter RESET_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final Set<String> ALLOWED_MIME_TYPES = Set.of(
            MediaType.IMAGE_PNG_VALUE,
            MediaType.IMAGE_JPEG_VALUE,
            "image/jpg",
            "image/bmp",
            MediaType.IMAGE_GIF_VALUE,
            "image/tiff",
            "image/webp",
            MediaType.APPLICATION_PDF_VALUE
    );
    private static final Set<String> PENDING_TASK_STATUSES = Set.of(STATUS_CREATED, STATUS_UPLOADED, STATUS_QUEUED, STATUS_PROCESSING);
    private static final Set<String> CANCELABLE_STATUSES = Set.of(STATUS_CREATED, STATUS_UPLOADED, STATUS_QUEUED);
    private static final Map<String, Integer> PLAN_DAILY_LIMITS = Map.of(
            "FREE", 5,
            "PRO_MONTH", 20,
            "PRO_YEAR", 50
    );

    private final AppUserService appUserService;
    private final IOcrTaskService ocrTaskService;
    private final IOcrResultCacheService ocrResultCacheService;
    private final IFileResourceService fileResourceService;
    private final ILicenseService licenseService;
    private final ILicenseFileService licenseFileService;
    private final ILicenseOcrRecordService licenseOcrRecordService;
    private final IReminderRuleService reminderRuleService;
    private final IReminderTaskService reminderTaskService;
    private final IShopService shopService;
    private final IUserMembershipService userMembershipService;
    private final IMembershipPlanService membershipPlanService;
    private final AliyunOssComponent aliyunOssComponent;
    private final OssProperties ossProperties;
    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;

    public List<KV<Long, String>> listLicenseTypes() {
        return Arrays.stream(AppLicenseType.values())
                .map(item -> new KV<>(item.getCode(), item.getLabel()))
                .toList();
    }

    public List<KV<Integer, String>> advanceReminderDays() {
        return AdvanceReminderDays.days();
    }

    public FileUploadTokenResponse createUploadToken(FileUploadTokenRequest request) {
        Long userId = currentUserId();
        appUserService.getByIdRequired(userId);
        validateUploadRequest(request.getFileName(), request.getFileSize(), request.getMimeType(), request.getFileHash());
        assertTempFileResourceCount(userId);

        String fileKey = buildFileResourceKey(userId, request.getMimeType());
        CredentialModel credentials = aliyunOssComponent.getStsCredentials();
        return FileUploadTokenResponse.builder()
                .fileKey(fileKey)
                .bucket(ossProperties.getBucket())
                .endpoint(resolveOssEndpoint())
                .accessKeyId(credentials.getAccessKeyId())
                .accessKeySecret(credentials.getAccessKeySecret())
                .securityToken(credentials.getSecurityToken())
                .expiration(formatExpiration(credentials.getExpiration()))
                .build();
    }

    @Transactional
    public CreateFileResourceResponse createFileResource(CreateFileResourceRequest request) {
        Long userId = currentUserId();
        appUserService.getByIdRequired(userId);
        validateUploadRequest(request.getFileName(), request.getFileSize(), request.getMimeType(), request.getFileHash());
        validateFileKeyOwnership(userId, request.getFileKey());
        if (!ossProperties.getBucket().equals(trimToNull(request.getBucket()))) {
            throw new BizException(ErrorCode.LICENSE_PERMISSION_DENIED, "bucket不匹配");
        }
        if (!aliyunOssComponent.doesObjectExist(request.getFileKey())) {
            throw new BizException(ErrorCode.INTERNAL_ERROR, "文件不存在或尚未上传完成");
        }

        FileResource byFileKey = fileResourceService.findByUserIdAndFileKey(userId, request.getFileKey());
        if (byFileKey != null) {
            return buildFileResourceResponse(byFileKey);
        }

        FileResource reusable = fileResourceService.findReusableByUserIdAndFileHash(userId, request.getFileHash().trim());
        if (reusable != null) {
            return buildFileResourceResponse(reusable);
        }

        FileResource resource = new FileResource();
        resource.setUserId(userId);
        resource.setFileKey(request.getFileKey().trim());
        resource.setFileHash(request.getFileHash().trim());
        resource.setFileName(request.getFileName().trim());
        resource.setFileSize(request.getFileSize());
        resource.setMimeType(normalizeMimeType(request.getMimeType()));
        resource.setBucket(request.getBucket().trim());
        resource.setStatus(FILE_STATUS_TEMP);
        resource.setBizType(FILE_BIZ_LICENSE);
        resource.setCreatedAt(LocalDateTime.now());
        resource.setUpdatedAt(LocalDateTime.now());
        fileResourceService.save(resource);
        return buildFileResourceResponse(resource);
    }

    public PageDTO<LicensePageItem> pageLicenses(LicensePageQuery query) {
        Long userId = currentUserId();
        appUserService.getByIdRequired(userId);

        long current = normalizeCurrent(query == null ? null : query.getCurrent());
        long size = normalizeSize(query == null ? null : query.getSize());

        String keyword = trimToNull(query == null ? null : query.getKeyword());
        Long licenseTypeId = query == null ? null : query.getLicenseTypeId();
        long total = licenseService.countByUserIdAndKeywordAndLicenseTypeId(userId, keyword, licenseTypeId);

        PageDTO<LicensePageItem> page = new PageDTO<>(current, size, total);
        if (total <= 0) {
            page.setRecords(Collections.emptyList());
            return page;
        }

        long offset = (current - 1) * size;
        List<License> licenses = licenseService.findPageByUserIdAndKeywordAndLicenseTypeIdOrderByExpireDate(userId, keyword, licenseTypeId, offset, size);
        Map<Long, String> coverUrls = buildCoverImageUrls(licenses);

        List<LicensePageItem> records = licenses.stream()
                .map(license -> LicensePageItem.builder()
                        .id(license.getId())
                        .licenseTypeId(license.getLicenseTypeId())
                        .licenseTypeName(resolveLicenseTypeName(license.getLicenseTypeId()))
                        .licenseName(license.getLicenseName())
                        .expireDate(license.getExpireDate())
                        .status(license.getStatus() == null ? null : license.getStatus().getCode())
                        .expireInDays(calculateExpireInDays(license.getExpireDate()))
                        .holderName(license.getHolderName())
                        .coverImageUrl(coverUrls.get(license.getId()))
                        .build())
                .toList();
        page.setRecords(records);
        return page;
    }

    @Transactional
    public OcrTaskResponse createOcrTask(CreateOcrTaskRequest request) {
        Long userId = currentUserId();
        appUserService.getByIdRequired(userId);
        assertQuotaAvailable(userId);
        assertPendingTaskCount(userId);

        FileResource resource = getFileResourceOwnedByCurrentUser(request.getFileResourceId());
        if (!List.of(FILE_STATUS_TEMP, FILE_STATUS_USED).contains(resource.getStatus())) {
            throw new BizException(ErrorCode.LICENSE_OCR_TASK_INVALID_STATUS, "文件资源状态不可用于OCR识别");
        }

        OcrResultCache cache = findCacheByHash(resource.getFileHash());
        OcrTask task = buildBaseTask(userId, resource);
        if (cache != null) {
            task.setStatus(STATUS_SUCCESS);
            task.setFromCache(YesNoStatus.YES);
            task.setParsedResult(writeJson(cache.getParsedResult()));
            task.setOcrProvider(cache.getOcrProvider());
            task.setLlmProvider(cache.getLlmProvider());
            task.setOcrRawText(cache.getOcrRawText());
            task.setOcrRawResult(cache.getOcrRawResult());
            task.setLlmRawResult(cache.getLlmRawResult());
            task.setConfidence(cache.getConfidence());
            task.setFinishedAt(LocalDateTime.now());
            ocrTaskService.save(task);
            return buildSuccessTaskResponse(task, true, false);
        }

        LocalDateTime now = LocalDateTime.now();
        task.setStatus(STATUS_QUEUED);
        task.setFromCache(YesNoStatus.NO);
        task.setQueuedAt(now);
        task.setUpdatedAt(now);
        ocrTaskService.save(task);
        enqueueTask(task);
        return OcrTaskResponse.builder()
                .taskId(task.getTaskId())
                .status(task.getStatus())
                .fromCache(false)
                .needUpload(false)
                .build();
    }

    @Deprecated
    public OcrTaskResponse notifyUploaded(String taskId, NotifyOcrUploadedRequest request) {
        return buildTaskStatusResponse(getTaskOwnedByCurrentUser(taskId));
    }

    public OcrTaskResponse getOcrTask(String taskId) {
        return buildTaskStatusResponse(getTaskOwnedByCurrentUser(taskId));
    }

    @Transactional
    public OcrTaskResponse cancelOcrTask(String taskId) {
        OcrTask task = getTaskOwnedByCurrentUser(taskId);
        if (!CANCELABLE_STATUSES.contains(task.getStatus())) {
            throw new BizException(ErrorCode.LICENSE_OCR_TASK_INVALID_STATUS);
        }
        task.setStatus(STATUS_CANCELLED);
        task.setUpdatedAt(LocalDateTime.now());
        ocrTaskService.updateById(task);
        return OcrTaskResponse.builder()
                .taskId(task.getTaskId())
                .status(task.getStatus())
                .fromCache(YesNoStatus.YES.equals(task.getFromCache()))
                .needUpload(false)
                .build();
    }

    public OcrQuotaResponse getOcrQuota() {
        Long userId = currentUserId();
        appUserService.getByIdRequired(userId);
        MembershipPlan plan = findCurrentPlan(userId);
        String planCode = plan == null ? "FREE" : plan.getPlanCode();
        int dailyLimit = PLAN_DAILY_LIMITS.getOrDefault(planCode, PLAN_DAILY_LIMITS.get("FREE"));
        long usedToday = readUsedToday(userId);
        return OcrQuotaResponse.builder()
                .planCode(planCode)
                .dailyLimit(dailyLimit)
                .usedToday(usedToday)
                .remainingToday(Math.max(dailyLimit - usedToday, 0))
                .resetTime(LocalDate.now().plusDays(1).atStartOfDay().format(RESET_TIME))
                .build();
    }

    @Transactional
    public CreateLicenseResponse createLicense(CreateLicenseRequest request) {
        Long userId = currentUserId();
        AppUser user = appUserService.getByIdRequired(userId);
        Shop shop = getOwnedShop(request.getShopId(), user.getId());
        validateLicenseRequest(request);

        OcrTask ocrTask = null;
        if (StringUtils.hasText(request.getOcrTaskId())) {
            ocrTask = getTaskOwnedByCurrentUser(request.getOcrTaskId());
            if (!STATUS_SUCCESS.equals(ocrTask.getStatus())) {
                throw new BizException(ErrorCode.LICENSE_OCR_TASK_INVALID_STATUS, "OCR任务未完成");
            }
        }

        List<FileResource> fileResources = getFileResourcesOwnedByCurrentUser(request.getFileResourceIds());
        validateCoverFileResource(request.getCoverFileResourceId(), fileResources);
        Long coverFileResourceId = request.getCoverFileResourceId() != null
                ? request.getCoverFileResourceId()
                : fileResources.get(0).getId();

        License license = new License();
        license.setShopId(shop == null ? null : shop.getId());
        license.setUserId(userId);
        license.setLicenseTypeId(request.getLicenseTypeId());
        license.setLicenseName(request.getLicenseName().trim());
        license.setLicenseNo(trimToNull(request.getLicenseNo()));
        license.setHolderName(trimToNull(request.getHolderName()));
        license.setIssuingAuthority(trimToNull(request.getIssuingAuthority()));
        license.setIssueDate(request.getIssueDate());
        license.setExpireDate(request.getExpireDate());
        license.setRemark(trimToNull(request.getRemark()));
        license.setConfirmed(YesNoStatus.YES);
        license.setStatus(resolveLicenseStatus(request.getExpireDate()));
        license.setRiskLevel(resolveRiskLevel(request.getExpireDate()));
        license.setDeleted(YesNoStatus.NO);
        license.setCreatedAt(LocalDateTime.now());
        license.setUpdatedAt(LocalDateTime.now());
        licenseService.save(license);

        bindLicenseFiles(license.getId(), fileResources, coverFileResourceId);
        markFileResourcesUsed(fileResources);

        if (ocrTask != null) {
            ocrTask.setLicenseId(license.getId());
            ocrTask.setUpdatedAt(LocalDateTime.now());
            ocrTaskService.updateById(ocrTask);

            LicenseOcrRecord record = new LicenseOcrRecord();
            record.setLicenseId(license.getId());
            record.setFileResourceId(ocrTask.getFileResourceId());
            record.setUserId(userId);
            record.setOcrProvider(ocrTask.getOcrProvider());
            record.setRawResult(ocrTask.getOcrRawResult());
            record.setParsedResult(ocrTask.getParsedResult());
            record.setConfidence(ocrTask.getConfidence());
            record.setStatus(OcrRecordStatus.SUCCESS);
            record.setCreatedAt(LocalDateTime.now());
            licenseOcrRecordService.save(record);
        }

        createReminderRulesAndTasks(license, request.getReminderDays());
        return CreateLicenseResponse.builder()
                .licenseId(license.getId())
                .status(license.getStatus().getCode())
                .riskLevel(license.getRiskLevel().getCode())
                .build();
    }

    @Transactional
    public int cleanupExpiredTempFileResources() {
        LocalDateTime deadline = LocalDateTime.now().minusHours(24);
        List<FileResource> expiredResources = fileResourceService.findExpiredTempResourcesBefore(deadline, 100);
        if (expiredResources.isEmpty()) {
            return 0;
        }

        int cleaned = 0;
        for (FileResource resource : expiredResources) {
            long boundCount = licenseFileService.countByFileResourceIdAndDeleted(resource.getId(), YesNoStatus.NO);
            if (boundCount > 0) {
                continue;
            }
            if (StringUtils.hasText(resource.getFileKey()) && aliyunOssComponent.doesObjectExist(resource.getFileKey())) {
                aliyunOssComponent.deleteObject(resource.getFileKey());
            }
            resource.setStatus(FILE_STATUS_DELETED);
            resource.setUpdatedAt(LocalDateTime.now());
            fileResourceService.updateById(resource);
            cleaned++;
        }
        return cleaned;
    }

    private CreateFileResourceResponse buildFileResourceResponse(FileResource resource) {
        return CreateFileResourceResponse.builder()
                .fileResourceId(resource.getId())
                .fileKey(resource.getFileKey())
                .fileHash(resource.getFileHash())
                .status(resource.getStatus())
                .build();
    }

    private void createReminderRulesAndTasks(License license, List<Integer> reminderDays) {
        if (license.getExpireDate() == null || reminderDays == null || reminderDays.isEmpty()) {
            return;
        }

        LocalDate expireDate = license.getExpireDate();
        Set<Integer> uniqueDays = new HashSet<>(reminderDays);
        for (Integer daysBefore : uniqueDays) {
            if (daysBefore == null || daysBefore < 0) {
                continue;
            }

            ReminderRule rule = new ReminderRule();
            rule.setLicenseId(license.getId());
            rule.setRemindDaysBefore(daysBefore);
            rule.setRemindType(ReminderType.APP);
            rule.setEnabled(com.vickllny.zz.app.domain.enums.EnableStatus.ENABLED);
            rule.setCreatedAt(LocalDateTime.now());
            rule.setUpdatedAt(LocalDateTime.now());
            reminderRuleService.save(rule);

            LocalDate remindDate = expireDate.minusDays(daysBefore);
            LocalDateTime remindTime = LocalDateTime.of(remindDate, LocalTime.of(9, 0));
            if (remindTime.isBefore(LocalDateTime.now())) {
                continue;
            }

            ReminderTask task = new ReminderTask();
            task.setLicenseId(license.getId());
            task.setShopId(license.getShopId());
            task.setUserId(license.getUserId());
            task.setRemindTime(remindTime);
            task.setRemindType(ReminderType.APP);
            task.setTitle("证照到期提醒");
            task.setContent(license.getLicenseName() + " 将在 " + daysBefore + " 天后到期");
            task.setStatus(ReminderTaskStatus.PENDING);
            task.setCreatedAt(LocalDateTime.now());
            task.setUpdatedAt(LocalDateTime.now());
            reminderTaskService.save(task);
        }
    }

    private void validateLicenseRequest(CreateLicenseRequest request) {
        if (!isValidLicenseTypeId(request.getLicenseTypeId())) {
            throw new BizException(ErrorCode.INTERNAL_ERROR, "证照类型不合法");
        }
        if (request.getFileResourceIds() == null || request.getFileResourceIds().isEmpty()) {
            throw new BizException(ErrorCode.INTERNAL_ERROR, "至少需要上传一张证照图片");
        }
    }

    private boolean isValidLicenseTypeId(Long licenseTypeId) {
        if (licenseTypeId == null) {
            return false;
        }
        return Arrays.stream(AppLicenseType.values()).anyMatch(item -> item.getCode().equals(licenseTypeId));
    }

    private void validateUploadRequest(String fileName, Long fileSize, String mimeType, String fileHash) {
        if (!StringUtils.hasText(fileName)) {
            throw new BizException(ErrorCode.INTERNAL_ERROR, "文件名不能为空");
        }
        if (fileSize == null || fileSize <= 0 || fileSize > MAX_FILE_SIZE) {
            throw new BizException(ErrorCode.LICENSE_OCR_FILE_TOO_LARGE);
        }
        String normalizedMimeType = normalizeMimeType(mimeType);
        if (!ALLOWED_MIME_TYPES.contains(normalizedMimeType)) {
            throw new BizException(ErrorCode.LICENSE_OCR_FILE_TYPE_INVALID);
        }
        String normalizedHash = fileHash == null ? "" : fileHash.trim();
        if (normalizedHash.length() != 64) {
            throw new BizException(ErrorCode.LICENSE_OCR_FILE_HASH_MISMATCH, "fileHash格式不正确");
        }
    }

    private void assertTempFileResourceCount(Long userId) {
        long count = fileResourceService.countTempResourcesByUserId(userId);
        if (count >= MAX_TEMP_FILE_RESOURCES) {
            throw new BizException(ErrorCode.TOO_MANY_REQUESTS, "临时文件过多，请先完成保存或稍后再试");
        }
    }

    private void validateFileKeyOwnership(Long userId, String fileKey) {
        String prefix = "license/upload/user_" + userId + "/";
        if (!StringUtils.hasText(fileKey) || !fileKey.startsWith(prefix)) {
            throw new BizException(ErrorCode.LICENSE_PERMISSION_DENIED, "文件不属于当前用户");
        }
    }

    private FileResource getFileResourceOwnedByCurrentUser(Long fileResourceId) {
        Long userId = currentUserId();
        FileResource resource = fileResourceService.findByIdAndUserId(fileResourceId, userId);
        if (resource == null || !userId.equals(resource.getUserId())) {
            throw new BizException(ErrorCode.LICENSE_PERMISSION_DENIED, "文件资源不存在或无权限");
        }
        return resource;
    }

    private List<FileResource> getFileResourcesOwnedByCurrentUser(List<Long> fileResourceIds) {
        if (fileResourceIds == null || fileResourceIds.isEmpty()) {
            throw new BizException(ErrorCode.INTERNAL_ERROR, "fileResourceIds不能为空");
        }
        Long userId = currentUserId();
        List<FileResource> resources = fileResourceService.findByIdListAndUserId(fileResourceIds, userId);
        if (resources.size() != fileResourceIds.size()) {
            throw new BizException(ErrorCode.INTERNAL_ERROR, "存在无效的文件资源");
        }
        Map<Long, FileResource> resourceMap = resources.stream()
                .collect(Collectors.toMap(FileResource::getId, Function.identity()));
        List<FileResource> orderedResources = fileResourceIds.stream()
                .map(resourceMap::get)
                .toList();
        for (FileResource resource : orderedResources) {
            if (resource == null || !userId.equals(resource.getUserId())) {
                throw new BizException(ErrorCode.LICENSE_PERMISSION_DENIED, "文件资源不存在或无权限");
            }
            if (!List.of(FILE_STATUS_TEMP, FILE_STATUS_USED).contains(resource.getStatus())) {
                throw new BizException(ErrorCode.INTERNAL_ERROR, "文件资源状态不可用于保存证照");
            }
        }
        return orderedResources;
    }

    private void validateCoverFileResource(Long coverFileResourceId, List<FileResource> fileResources) {
        if (coverFileResourceId == null) {
            return;
        }
        boolean matched = fileResources.stream().anyMatch(item -> coverFileResourceId.equals(item.getId()));
        if (!matched) {
            throw new BizException(ErrorCode.INTERNAL_ERROR, "封面文件必须包含在fileResourceIds中");
        }
    }

    private void bindLicenseFiles(Long licenseId, List<FileResource> fileResources, Long coverFileResourceId) {
        for (FileResource resource : fileResources) {
            LicenseFile licenseFile = new LicenseFile();
            licenseFile.setLicenseId(licenseId);
            licenseFile.setFileResourceId(resource.getId());
            licenseFile.setFileType(resolveFileType(resource.getMimeType()));
            licenseFile.setFileKey(resource.getFileKey());
            licenseFile.setFileHash(resource.getFileHash());
            licenseFile.setFileName(resource.getFileName());
            licenseFile.setFileSize(resource.getFileSize());
            licenseFile.setMimeType(resource.getMimeType());
            licenseFile.setIsCover(coverFileResourceId.equals(resource.getId()) ? YesNoStatus.YES : YesNoStatus.NO);
            licenseFile.setCreatedAt(LocalDateTime.now());
            licenseFile.setDeleted(YesNoStatus.NO);
            licenseFileService.save(licenseFile);
        }
    }

    private void markFileResourcesUsed(List<FileResource> fileResources) {
        for (FileResource resource : fileResources) {
            if (FILE_STATUS_USED.equals(resource.getStatus())) {
                continue;
            }
            resource.setStatus(FILE_STATUS_USED);
            resource.setUpdatedAt(LocalDateTime.now());
            fileResourceService.updateById(resource);
        }
    }

    private Shop getOwnedShop(Long shopId, Long userId) {
        if (shopId == null) {
            return null;
        }
        Shop shop = shopService.findByIdAndOwnerUserId(shopId, userId);
        if (shop == null || YesNoStatus.YES.equals(shop.getDeleted())) {
            throw new BizException(ErrorCode.LICENSE_SHOP_NOT_FOUND);
        }
        return shop;
    }

    private OcrTaskResponse buildTaskStatusResponse(OcrTask task) {
        if (STATUS_SUCCESS.equals(task.getStatus())) {
            return buildSuccessTaskResponse(task, YesNoStatus.YES.equals(task.getFromCache()), false);
        }
        if (STATUS_FAILED.equals(task.getStatus())) {
            return OcrTaskResponse.builder()
                    .taskId(task.getTaskId())
                    .status(task.getStatus())
                    .fromCache(false)
                    .needUpload(false)
                    .failReason(task.getFailReason())
                    .build();
        }
        if (Set.of(STATUS_QUEUED, STATUS_PROCESSING, STATUS_UPLOADED).contains(task.getStatus())) {
            return OcrTaskResponse.builder()
                    .taskId(task.getTaskId())
                    .status(task.getStatus())
                    .fromCache(false)
                    .needUpload(false)
                    .message("正在识别证照信息，请稍候")
                    .build();
        }
        if (STATUS_CREATED.equals(task.getStatus())) {
            return OcrTaskResponse.builder()
                    .taskId(task.getTaskId())
                    .status(task.getStatus())
                    .fromCache(false)
                    .needUpload(false)
                    .build();
        }
        return OcrTaskResponse.builder()
                .taskId(task.getTaskId())
                .status(task.getStatus())
                .fromCache(YesNoStatus.YES.equals(task.getFromCache()))
                .needUpload(false)
                .build();
    }

    private OcrTaskResponse buildSuccessTaskResponse(OcrTask task, boolean fromCache, boolean needUpload) {
        return OcrTaskResponse.builder()
                .taskId(task.getTaskId())
                .status(task.getStatus())
                .fromCache(fromCache)
                .needUpload(needUpload)
                .result(readJson(task.getParsedResult()))
                .build();
    }

    private OcrTask buildBaseTask(Long userId, FileResource resource) {
        OcrTask task = new OcrTask();
        task.setTaskId(generateTaskId());
        task.setUserId(userId);
        task.setFileResourceId(resource.getId());
        task.setFileHash(resource.getFileHash());
        task.setFileKey(resource.getFileKey());
        task.setFileName(resource.getFileName());
        task.setFileSize(resource.getFileSize());
        task.setMimeType(resource.getMimeType());
        task.setRetryCount(0);
        task.setMaxRetryCount(3);
        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());
        return task;
    }

    private void assertQuotaAvailable(Long userId) {
        OcrQuotaResponse quota = getOcrQuota();
        if (quota.getRemainingToday() <= 0) {
            throw new BizException(ErrorCode.LICENSE_OCR_QUOTA_EXCEEDED);
        }
    }

    private void assertPendingTaskCount(Long userId) {
        long count = ocrTaskService.countByUserIdAndStatusSet(userId, PENDING_TASK_STATUSES);
        if (count >= MAX_PENDING_TASKS) {
            throw new BizException(ErrorCode.TOO_MANY_REQUESTS, "未完成识别任务过多，请稍后再试");
        }
    }

    private OcrResultCache findCacheByHash(String fileHash) {
        return ocrResultCacheService.findByFileHash(fileHash);
    }

    private OcrTask getTaskOwnedByCurrentUser(String taskId) {
        Long userId = currentUserId();
        OcrTask task = ocrTaskService.findByTaskIdAndUserId(taskId, userId);
        if (task == null) {
            throw new BizException(ErrorCode.LICENSE_OCR_TASK_NOT_FOUND);
        }
        return task;
    }

    private void enqueueTask(OcrTask task) {
        Map<String, String> message = new HashMap<>();
        message.put("taskId", task.getTaskId());
        message.put("userId", String.valueOf(task.getUserId()));
        message.put("fileHash", task.getFileHash());
        message.put("fileKey", task.getFileKey());
        stringRedisTemplate.opsForStream().add(OCR_TASK_STREAM_KEY, message);
    }

    private MembershipPlan findCurrentPlan(Long userId) {
        UserMembership membership = userMembershipService.findCurrentActiveByUserId(userId, LocalDateTime.now());
        if (membership == null) {
            return null;
        }
        return membershipPlanService.findByPlanId(membership.getPlanId());
    }

    private Map<Long, String> buildCoverImageUrls(List<License> licenses) {
        if (licenses == null || licenses.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Long> licenseIds = licenses.stream()
                .map(License::getId)
                .toList();
        List<LicenseFile> files = licenseFileService.findByLicenseIdListAndIsCoverAndDeleted(licenseIds, YesNoStatus.YES, YesNoStatus.NO);
        Map<Long, LicenseFile> fileMap = new LinkedHashMap<>();
        for (LicenseFile file : files) {
            if (file.getLicenseId() != null) {
                fileMap.putIfAbsent(file.getLicenseId(), file);
            }
        }
        Map<Long, String> result = new HashMap<>(fileMap.size());
        for (Map.Entry<Long, LicenseFile> entry : fileMap.entrySet()) {
            result.put(entry.getKey(), resolveCoverImageUrl(entry.getValue()));
        }
        return result;
    }

    private String resolveCoverImageUrl(LicenseFile file) {
        if (file == null) {
            return null;
        }
        if (StringUtils.hasText(file.getFileKey())) {
            return aliyunOssComponent.createPresignedGetUrl(file.getFileKey(), Duration.ofMinutes(3));
        }
        if (StringUtils.hasText(file.getStoragePath())) {
            return aliyunOssComponent.createPresignedGetUrl(file.getStoragePath(), Duration.ofMinutes(3));
        }
        return trimToNull(file.getFileUrl());
    }

    private String resolveLicenseTypeName(Long licenseTypeId) {
        if (licenseTypeId == null) {
            return null;
        }
        return Arrays.stream(AppLicenseType.values())
                .filter(item -> item.getCode().equals(licenseTypeId))
                .map(AppLicenseType::getLabel)
                .findFirst()
                .orElse(null);
    }

    private long normalizeCurrent(Long current) {
        return current == null || current < 1 ? 1L : current;
    }

    private long normalizeSize(Long size) {
        if (size == null || size < 1) {
            return 10L;
        }
        return size;
    }

    private Long calculateExpireInDays(LocalDate expireDate) {
        if (expireDate == null) {
            return null;
        }
        return expireDate.toEpochDay() - LocalDate.now().toEpochDay();
    }

    private long readUsedToday(Long userId) {
        String value = stringRedisTemplate.opsForValue().get(buildQuotaKey(userId));
        if (!StringUtils.hasText(value)) {
            return 0L;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException exception) {
            return 0L;
        }
    }

    private String buildQuotaKey(Long userId) {
        return "license:ocr:quota:" + userId + ":" + LocalDate.now().format(TASK_DATE);
    }

    private Long currentUserId() {
        Long userId = UserContextHolder.getUserId();
        if (userId == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        return userId;
    }

    private String generateTaskId() {
        return "ocr_" + LocalDate.now().format(TASK_DATE) + "_" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }

    private String buildFileResourceKey(Long userId, String mimeType) {
        return "license/upload/user_" + userId + "/" + LocalDate.now().format(TASK_DATE) + "/" + UUID.randomUUID().toString().replace("-", "") + extensionOf(mimeType);
    }

    private String extensionOf(String mimeType) {
        String normalized = normalizeMimeType(mimeType);
        return switch (normalized) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            case "application/pdf" -> ".pdf";
            case "image/gif" -> ".gif";
            case "image/bmp" -> ".bmp";
            case "image/tiff" -> ".tiff";
            default -> ".jpg";
        };
    }

    private FileType resolveFileType(String mimeType) {
        String normalized = normalizeMimeType(mimeType);
        if (MediaType.APPLICATION_PDF_VALUE.equals(normalized)) {
            return FileType.PDF;
        }
        if (normalized.startsWith("image/")) {
            return FileType.IMAGE;
        }
        return FileType.OTHER;
    }

    private String normalizeMimeType(String mimeType) {
        return mimeType == null ? "" : mimeType.trim().toLowerCase(Locale.ROOT);
    }

    private String resolveOssEndpoint() {
        if (StringUtils.hasText(ossProperties.getEndpoint())) {
            return ossProperties.getEndpoint();
        }
        return "https://oss-" + ossProperties.getRegion() + ".aliyuncs.com";
    }

    private String formatExpiration(long expiration) {
        if (expiration <= 0) {
            return null;
        }
        Instant instant = expiration > 1_000_000_000_000L
                ? Instant.ofEpochMilli(expiration)
                : Instant.ofEpochSecond(expiration);
        return DateTimeFormatter.ISO_INSTANT.format(instant);
    }

    private JsonNode readJson(String json) {
        if (!StringUtils.hasText(json)) {
            return null;
        }
        try {
            return objectMapper.readTree(json);
        } catch (Exception exception) {
            return objectMapper.getNodeFactory().textNode(json);
        }
    }

    private String writeJson(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception exception) {
            throw new BizException(ErrorCode.INTERNAL_ERROR, "JSON序列化失败");
        }
    }

    private String trimToNull(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }

    private LicenseStatus resolveLicenseStatus(LocalDate expireDate) {
        if (expireDate == null) {
            return LicenseStatus.NORMAL;
        }
        LocalDate today = LocalDate.now();
        if (expireDate.isBefore(today)) {
            return LicenseStatus.EXPIRED;
        }
        if (!expireDate.isAfter(today.plusDays(30))) {
            return LicenseStatus.EXPIRING;
        }
        return LicenseStatus.NORMAL;
    }

    private RiskLevel resolveRiskLevel(LocalDate expireDate) {
        if (expireDate == null) {
            return RiskLevel.LOW;
        }
        LocalDate today = LocalDate.now();
        if (!expireDate.isAfter(today.plusDays(7))) {
            return RiskLevel.HIGH;
        }
        if (!expireDate.isAfter(today.plusDays(30))) {
            return RiskLevel.MEDIUM;
        }
        return RiskLevel.LOW;
    }
}
