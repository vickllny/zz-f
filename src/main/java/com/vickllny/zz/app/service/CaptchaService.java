package com.vickllny.zz.app.service;

import com.vickllny.zz.app.dto.auth.CaptchaResponse;
import com.vickllny.zz.app.exception.BizException;
import com.vickllny.zz.app.exception.ErrorCode;
import com.vickllny.zz.app.properties.SecurityProperties;
import com.vickllny.zz.app.security.AuthRedisKeys;
import com.vickllny.zz.app.security.CaptchaRedisValue;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import javax.imageio.ImageIO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 图形验证码服务。
 */
@Service
@RequiredArgsConstructor
public class CaptchaService {

    private static final String CHARACTERS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private final AuthRedisService authRedisService;
    private final SecurityProperties securityProperties;

    public CaptchaResponse createCaptcha() {
        String captchaId = UUID.randomUUID().toString();
        String code = randomCode(4);
        authRedisService.setCaptcha(
            AuthRedisKeys.captcha(captchaId),
            new CaptchaRedisValue(code, 0, LocalDateTime.now().plusSeconds(securityProperties.getCaptcha().getExpireSeconds()).toString()),
            Duration.ofSeconds(securityProperties.getCaptcha().getExpireSeconds())
        );
        return new CaptchaResponse(captchaId, "data:image/png;base64," + renderImageBase64(code));
    }

    public void verifyCaptcha(String captchaId, String captchaCode) {
        if (!securityProperties.getCaptcha().isEnabled()) {
            return;
        }
        String key = AuthRedisKeys.captcha(captchaId);
        CaptchaRedisValue value = authRedisService.getCaptcha(key)
            .orElseThrow(() -> new BizException(ErrorCode.CAPTCHA_INVALID));
        if (captchaCode == null || !value.getCode().equalsIgnoreCase(captchaCode)) {
            int nextFailCount = value.getFailCount() + 1;
            if (nextFailCount >= securityProperties.getCaptcha().getMaxFailCount()) {
                authRedisService.delete(key);
            } else {
                authRedisService.setCaptcha(
                    key,
                    new CaptchaRedisValue(value.getCode(), nextFailCount, value.getExpireAt()),
                    Duration.ofSeconds(authRedisService.getExpireSeconds(key).orElse(securityProperties.getCaptcha().getExpireSeconds()))
                );
            }
            throw new BizException(ErrorCode.CAPTCHA_INVALID);
        }
        authRedisService.delete(key);
    }

    private String randomCode(int length) {
        StringBuilder builder = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            builder.append(CHARACTERS.charAt(ThreadLocalRandom.current().nextInt(CHARACTERS.length())));
        }
        return builder.toString().toUpperCase(Locale.ROOT);
    }

    private String renderImageBase64(String code) {
        try {
            BufferedImage image = new BufferedImage(120, 40, BufferedImage.TYPE_INT_RGB);
            Graphics2D graphics = image.createGraphics();
            graphics.setColor(Color.WHITE);
            graphics.fillRect(0, 0, 120, 40);
            graphics.setFont(new Font("Arial", Font.BOLD, 24));

            for (int i = 0; i < 6; i++) {
                graphics.setColor(randomColor());
                graphics.drawLine(randomInt(0, 120), randomInt(0, 40), randomInt(0, 120), randomInt(0, 40));
            }

            for (int i = 0; i < code.length(); i++) {
                graphics.setColor(randomColor());
                graphics.drawString(String.valueOf(code.charAt(i)), 20 + i * 20, 28 + randomInt(-3, 4));
            }
            graphics.dispose();

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            ImageIO.write(image, "png", outputStream);
            return Base64.getEncoder().encodeToString(outputStream.toByteArray());
        } catch (Exception exception) {
            throw new BizException(ErrorCode.INTERNAL_ERROR);
        }
    }

    private int randomInt(int minInclusive, int maxExclusive) {
        return ThreadLocalRandom.current().nextInt(minInclusive, maxExclusive);
    }

    private Color randomColor() {
        return new Color(randomInt(20, 180), randomInt(20, 180), randomInt(20, 180));
    }
}
