package com.vickllny.zz.app.service;

import com.aliyun.sdk.service.ocr_api20210707.AsyncClient;
import com.aliyun.sdk.service.ocr_api20210707.models.RecognizeBasicRequest;
import com.aliyun.sdk.service.ocr_api20210707.models.RecognizeBasicResponse;
import com.aliyun.sdk.service.ocr_api20210707.models.RecognizeBasicResponseBody;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vickllny.zz.app.domain.AiUsageRecord;
import com.vickllny.zz.app.domain.OcrResultCache;
import com.vickllny.zz.app.domain.OcrTask;
import com.vickllny.zz.app.domain.enums.AppLicenseType;
import com.vickllny.zz.app.domain.enums.YesNoStatus;
import com.vickllny.zz.app.dto.license.LicenseInfoDTO;
import com.vickllny.zz.app.dto.license.LicenseParseResult;
import com.vickllny.zz.app.mapper.AiUsageRecordMapper;
import com.vickllny.zz.app.mapper.OcrResultCacheMapper;
import com.vickllny.zz.app.mapper.OcrTaskMapper;
import com.vickllny.zz.config.AliyunOssComponent;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.connection.stream.Consumer;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.connection.stream.RecordId;
import org.springframework.data.redis.connection.stream.StreamOffset;
import org.springframework.data.redis.connection.stream.StreamReadOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * OCR 异步任务 Worker。
 * 从 Redis Stream 拉取任务，并通过专属线程池执行 OCR 处理。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LicenseOcrWorker {

    private static final String STREAM_GROUP = "license-ocr-worker";
    private static final String STATUS_QUEUED = "QUEUED";
    private static final String STATUS_PROCESSING = "PROCESSING";
    private static final String STATUS_SUCCESS = "SUCCESS";
    private static final String STATUS_FAILED = "FAILED";
    private static final String USAGE_TYPE = "AI_RECOGNIZE";
    private static final DateTimeFormatter QUOTA_DAY = DateTimeFormatter.ofPattern("yyyyMMdd");
    private final String consumerName = "consumer-" + UUID.randomUUID();

    private final StringRedisTemplate stringRedisTemplate;
    private final OcrTaskMapper ocrTaskMapper;
    private final OcrResultCacheMapper ocrResultCacheMapper;
    private final AiUsageRecordMapper aiUsageRecordMapper;
    private final AsyncClient ocrClient;
    private final AliyunOssComponent aliyunOssComponent;
    private final ObjectMapper objectMapper;
    private final LicenseAiService licenseAiService;
    @Qualifier("ocrWorkerExecutor")
    private final ThreadPoolTaskExecutor ocrWorkerExecutor;

    @Scheduled(fixedDelay = 1000L, initialDelay = 3000L)
    public void poll() {
        ensureConsumerGroup();
        int availableSlots = availableSlots();
        if (availableSlots <= 0) {
            return;
        }

        List<MapRecord<String, Object, Object>> records = stringRedisTemplate.opsForStream().read(
                Consumer.from(STREAM_GROUP, consumerName()),
                StreamReadOptions.empty().count(availableSlots).block(Duration.ofMillis(200)),
                StreamOffset.create(AppLicenseService.OCR_TASK_STREAM_KEY, ReadOffset.lastConsumed())
        );
        if (records == null || records.isEmpty()) {
            return;
        }

        for (MapRecord<String, Object, Object> record : records) {
            ocrWorkerExecutor.execute(() -> processRecord(record));
        }
    }

    private void processRecord(MapRecord<String, Object, Object> record) {
        try {
            String taskId = stringValue(record.getValue().get("taskId"));
            if (!StringUtils.hasText(taskId)) {
                ackAndDelete(record);
                return;
            }
            handleTask(taskId);
            ackAndDelete(record);
        } catch (Exception exception) {
            log.error("ocr worker process record failed, recordId={}", record.getId(), exception);
            ackAndDelete(record);
        }
    }

    @Transactional
    public void handleTask(String taskId) {
        OcrTask task = ocrTaskMapper.selectOne(new LambdaQueryWrapper<OcrTask>()
                .eq(OcrTask::getTaskId, taskId)
                .last("limit 1"));
        if (task == null || !STATUS_QUEUED.equals(task.getStatus())) {
            return;
        }

        OcrResultCache cache = findCacheByHash(task.getFileHash());
        if (cache != null) {
            markSuccessFromCache(task, cache);
            return;
        }

        try {
            task.setStatus(STATUS_PROCESSING);
            task.setStartedAt(LocalDateTime.now());
            task.setUpdatedAt(LocalDateTime.now());
            ocrTaskMapper.updateById(task);

            RecognizeResult result = recognize(task);
            LicenseInfoDTO parsed = parseLicenseInfo(result.text());
            BigDecimal confidence = calculateConfidence(parsed);

            task.setStatus(STATUS_SUCCESS);
            task.setOcrProvider("aliyun-ocr");
            task.setOcrRawText(result.text());
            task.setOcrRawResult(result.rawResult());
            task.setParsedResult(writeJson(parsed));
            task.setConfidence(confidence);
            task.setFinishedAt(LocalDateTime.now());
            task.setUpdatedAt(LocalDateTime.now());
            ocrTaskMapper.updateById(task);

            saveCache(task, parsed, confidence);
            saveUsage(task);
            incrementQuota(task.getUserId());
        } catch (Exception exception) {
            handleFailure(task, exception);
        }
    }

    private RecognizeResult recognize(OcrTask task) throws Exception {
        String signedUrl = createSignedUrl(task.getFileKey());
        RecognizeBasicRequest request = RecognizeBasicRequest.builder()
                .url(signedUrl)
                .needRotate(false)
                .build();
        CompletableFuture<RecognizeBasicResponse> future = ocrClient.recognizeBasic(request);
        RecognizeBasicResponse response = future.get(30, TimeUnit.SECONDS);
        RecognizeBasicResponseBody body = response.getBody();
        String text = extractOcrText(body);
        String rawResult = writeJson(body);
        if (!StringUtils.hasText(text)) {
            throw new IllegalStateException("OCR未识别到有效文本");
        }
        return new RecognizeResult(text, rawResult);
    }

    private String extractOcrText(RecognizeBasicResponseBody body) {
        if (body == null) {
            return null;
        }
        String data = body.getData();
        if (!StringUtils.hasText(data)) {
            return null;
        }
        try {
            JsonNode node = objectMapper.readTree(data);
            if (node.isTextual()) {
                return sanitizeOcrText(node.asText());
            }
            if (node.hasNonNull("content")) {
                return sanitizeOcrText(node.get("content").asText());
            }
            if (node.hasNonNull("text")) {
                return sanitizeOcrText(node.get("text").asText());
            }
        } catch (Exception ignored) {
        }
        return sanitizeOcrText(data);
    }

    private String sanitizeOcrText(String text) {
        if (!StringUtils.hasText(text)) {
            return null;
        }
        return text
                .replaceAll("[\\r\\n]+", " ")
                .replaceAll("[\\u0000-\\u001F\\u007F\\u200B\\uFEFF]", "")
                .replaceAll("[^\\p{IsHan}\\p{L}\\p{N}\\p{Punct}\\s]", "")
                .replaceAll("\\s{2,}", " ")
                .trim();
    }

    private String createSignedUrl(String fileKey) throws Exception {
        return aliyunOssComponent.createPresignedGetUrl(fileKey, Duration.ofMinutes(15));
    }

    private void markSuccessFromCache(OcrTask task, OcrResultCache cache) {
        task.setStatus(STATUS_SUCCESS);
        task.setFromCache(YesNoStatus.YES);
        task.setOcrProvider(cache.getOcrProvider());
        task.setLlmProvider(cache.getLlmProvider());
        task.setOcrRawText(cache.getOcrRawText());
        task.setOcrRawResult(cache.getOcrRawResult());
        task.setLlmRawResult(cache.getLlmRawResult());
        task.setParsedResult(writeJson(cache.getParsedResult()));
        task.setConfidence(cache.getConfidence());
        task.setFinishedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());
        ocrTaskMapper.updateById(task);
    }

    private void saveCache(OcrTask task, LicenseInfoDTO parsedResult, BigDecimal confidence) {
        OcrResultCache cache = findCacheByHash(task.getFileHash());
        if (cache == null) {
            cache = new OcrResultCache();
            cache.setFileHash(task.getFileHash());
            cache.setCreatedAt(LocalDateTime.now());
            cache.setHitCount(0);
            cache.setOcrProvider(task.getOcrProvider());
            cache.setLlmProvider(task.getLlmProvider());
            cache.setOcrRawText(task.getOcrRawText());
            cache.setOcrRawResult(task.getOcrRawResult());
            cache.setLlmRawResult(task.getLlmRawResult());
            cache.setParsedResult(parsedResult);
            cache.setConfidence(confidence);
            cache.setUpdatedAt(LocalDateTime.now());
            ocrResultCacheMapper.insert(cache);
            return;
        }
        cache.setOcrProvider(task.getOcrProvider());
        cache.setLlmProvider(task.getLlmProvider());
        cache.setOcrRawText(task.getOcrRawText());
        cache.setOcrRawResult(task.getOcrRawResult());
        cache.setLlmRawResult(task.getLlmRawResult());
        cache.setParsedResult(parsedResult);
        cache.setConfidence(confidence);
        cache.setUpdatedAt(LocalDateTime.now());
        ocrResultCacheMapper.updateById(cache);
    }

    private void saveUsage(OcrTask task) {
        AiUsageRecord record = new AiUsageRecord();
        record.setUserId(task.getUserId());
        record.setTaskId(task.getTaskId());
        record.setUsageType(USAGE_TYPE);
        record.setProvider("aliyun-ocr");
        record.setUsageDate(LocalDate.now());
        record.setSuccess(YesNoStatus.YES);
        record.setCreatedAt(LocalDateTime.now());
        aiUsageRecordMapper.insert(record);
    }

    private void incrementQuota(Long userId) {
        String key = "license:ocr:quota:" + userId + ":" + LocalDate.now().format(QUOTA_DAY);
        stringRedisTemplate.opsForValue().increment(key);
        stringRedisTemplate.expire(key, Duration.ofDays(2));
    }

    private void handleFailure(OcrTask task, Exception exception) {
        int retryCount = Optional.ofNullable(task.getRetryCount()).orElse(0) + 1;
        int maxRetryCount = Optional.ofNullable(task.getMaxRetryCount()).orElse(3);
        task.setRetryCount(retryCount);
        task.setFailReason(userFriendlyMessage(exception));
        task.setUpdatedAt(LocalDateTime.now());
        if (retryCount < maxRetryCount) {
            task.setStatus(STATUS_QUEUED);
            task.setQueuedAt(LocalDateTime.now());
            ocrTaskMapper.updateById(task);
            requeue(task);
            return;
        }
        task.setStatus(STATUS_FAILED);
        task.setFinishedAt(LocalDateTime.now());
        ocrTaskMapper.updateById(task);
    }

    private void requeue(OcrTask task) {
        stringRedisTemplate.opsForStream().add(AppLicenseService.OCR_TASK_STREAM_KEY, Map.of(
                "taskId", task.getTaskId(),
                "userId", String.valueOf(task.getUserId()),
                "fileHash", task.getFileHash(),
                "fileKey", task.getFileKey()
        ));
    }

    private OcrResultCache findCacheByHash(String fileHash) {
        return ocrResultCacheMapper.selectOne(new LambdaQueryWrapper<OcrResultCache>()
                .eq(OcrResultCache::getFileHash, fileHash)
                .last("limit 1"));
    }

    private LicenseInfoDTO parseLicenseInfo(String text) {
        LicenseInfoDTO dto = new LicenseInfoDTO();
        String normalized = normalizeText(text);

        final AppLicenseType appLicenseType = AppLicenseType.ofText(normalized);
        dto.setLicenseTypeId(appLicenseType.getCode());
        dto.setLicenseName(appLicenseType.getLabel());

        LicenseParseResult parsed = licenseAiService.parse(normalized);
        if (parsed != null) {
            dto.setLicenseNo(emptyToNull(parsed.getLicenseNo()));
            dto.setHolderName(emptyToNull(parsed.getHolderName()));
            dto.setIssuingAuthority(emptyToNull(parsed.getIssuingAuthority()));
            dto.setParsedText(emptyToNull(parsed.getParsedText()));
            dto.setIssueDate(parseDate(parsed.getIssueDate()));
            dto.setExpireDate(parseDate(parsed.getExpireDate()));
        }
        return dto;
    }

    private BigDecimal calculateConfidence(LicenseInfoDTO dto) {
        int score = 0;
        if (dto.getLicenseTypeId() != null) {
            score++;
        }
        if (StringUtils.hasText(dto.getLicenseNo())) {
            score++;
        }
        if (StringUtils.hasText(dto.getHolderName())) {
            score++;
        }
        if (dto.getExpireDate() != null) {
            score++;
        }
        return BigDecimal.valueOf(0.4 + score * 0.1).min(BigDecimal.valueOf(0.9));
    }

    private String normalizeText(String text) {
        return text == null ? "" : text.replace("\\r", "").trim();
    }

    private String emptyToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private LocalDate parseDate(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        String normalized = value.replace("年", "-")
                .replace("月", "-")
                .replace("日", "")
                .replace(".", "-")
                .replace("/", "-")
                .trim();
        for (String pattern : List.of("yyyy-M-d", "yyyy-MM-dd")) {
            try {
                return LocalDate.parse(normalized, DateTimeFormatter.ofPattern(pattern));
            } catch (DateTimeParseException ignored) {
            }
        }
        return null;
    }

    private String userFriendlyMessage(Exception exception) {
        String message = exception.getMessage();
        if (!StringUtils.hasText(message)) {
            return "证照识别失败，请稍后重试";
        }
        if (message.contains("timeout") || message.contains("Timed out")) {
            return "OCR处理超时，请稍后重试";
        }
        if (message.contains("OCR未识别到有效文本")) {
            return "证照图片不清晰，请重新拍摄";
        }
        return "证照识别失败，请稍后重试";
    }

    private void ensureConsumerGroup() {
        try {
            stringRedisTemplate.opsForStream().createGroup(AppLicenseService.OCR_TASK_STREAM_KEY, ReadOffset.latest(), STREAM_GROUP);
        } catch (DataAccessException exception) {
            String message = exception.getMessage();
            if (message != null && message.contains("BUSYGROUP")) {
                return;
            }
            try {
                RecordId initRecordId = stringRedisTemplate.opsForStream().add(AppLicenseService.OCR_TASK_STREAM_KEY, Map.of("init", "1"));
                stringRedisTemplate.opsForStream().createGroup(AppLicenseService.OCR_TASK_STREAM_KEY, ReadOffset.latest(), STREAM_GROUP);
                if (initRecordId != null) {
                    stringRedisTemplate.opsForStream().delete(AppLicenseService.OCR_TASK_STREAM_KEY, initRecordId);
                }
            } catch (Exception ignored) {
            }
        } catch (Exception ignored) {
        }
    }

    private int availableSlots() {
        if (ocrWorkerExecutor.getThreadPoolExecutor() == null) {
            return 0;
        }
        int active = ocrWorkerExecutor.getThreadPoolExecutor().getActiveCount();
        int queued = ocrWorkerExecutor.getThreadPoolExecutor().getQueue().size();
        return Math.max(5 - active - queued, 0);
    }

    private void ackAndDelete(MapRecord<String, Object, Object> record) {
        try {
            stringRedisTemplate.opsForStream().acknowledge(STREAM_GROUP, record);
            stringRedisTemplate.opsForStream().delete(AppLicenseService.OCR_TASK_STREAM_KEY, record.getId());
        } catch (Exception exception) {
            log.warn("ack stream record failed, recordId={}", record.getId(), exception);
        }
    }

    private String consumerName() {
        return consumerName;
    }

    private String stringValue(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception exception) {
            throw new IllegalStateException("JSON序列化失败", exception);
        }
    }

    private record RecognizeResult(String text, String rawResult) {
    }
}
