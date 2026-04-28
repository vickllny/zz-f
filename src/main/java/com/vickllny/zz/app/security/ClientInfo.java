package com.vickllny.zz.app.security;

import lombok.Builder;
import lombok.Data;

/**
 * 客户端信息上下文。
 */
@Data
@Builder
public class ClientInfo {

    private String ip;
    private String userAgent;
    private String deviceId;
    private String platform;
}
