package com.vickllny.zz.app.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 认证安全相关配置。
 */
@Data
@ConfigurationProperties(prefix = "security")
public class SecurityProperties {

    private Captcha captcha = new Captcha();
    private Sms sms = new Sms();
    private Login login = new Login();
    private Refresh refresh = new Refresh();

    @Data
    public static class Captcha {
        private boolean enabled = true;
        private long expireSeconds = 300;
        private int maxFailCount = 5;
    }

    @Data
    public static class Sms {
        private long cooldownSeconds = 60;
        private int dailyLimitPerPhone = 10;
        private int dailyLimitPerDevice = 20;
        private int ipMinuteLimit = 20;
        private long codeExpireSeconds = 300;
        private int codeMaxFailCount = 5;
    }

    @Data
    public static class Login {
        private int failLockThreshold = 5;
        private long lockMinutes = 15;
        private int ipMinuteLimit = 30;
        private int deviceMinuteLimit = 30;
    }

    @Data
    public static class Refresh {
        private int ipMinuteLimit = 60;
        private int deviceMinuteLimit = 60;
        private long expireSeconds = 604800;
        private boolean rotationEnabled = true;
    }
}
