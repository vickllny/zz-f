package com.vickllny.zz.app.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class FileResourceCleanupJob {

    private final AppLicenseService appLicenseService;

    @Scheduled(fixedDelay = 3600000L, initialDelay = 600000L)
    public void cleanupTempResources() {
        int cleaned = appLicenseService.cleanupExpiredTempFileResources();
        if (cleaned > 0) {
            log.info("cleaned expired temp file resources, count={}", cleaned);
        }
    }
}
