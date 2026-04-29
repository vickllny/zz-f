package com.vickllny.zz.app.security;

/**
 * 客户端上下文持有器。
 */
public final class ClientInfoHolder {

    private static final ThreadLocal<ClientInfo> CONTEXT = new ThreadLocal<>();

    private ClientInfoHolder() {
    }

    public static void set(ClientInfo clientInfo) {
        CONTEXT.set(clientInfo);
    }

    public static ClientInfo get() {
        return CONTEXT.get();
    }

    public static ClientInfo merge(String deviceId, String platform) {
        ClientInfo current = CONTEXT.get();
        if (current == null) {
            return ClientInfo.builder()
                .ip("unknown")
                .userAgent("")
                .deviceId(deviceId)
                .platform(platform)
                .build();
        }
        return ClientInfo.builder()
            .ip(current.getIp())
            .userAgent(current.getUserAgent())
            .deviceId(deviceId != null ? deviceId : current.getDeviceId())
            .platform(platform != null ? platform : current.getPlatform())
            .build();
    }

    public static void clear() {
        CONTEXT.remove();
    }
}
