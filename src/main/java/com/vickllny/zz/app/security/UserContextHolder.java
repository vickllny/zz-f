package com.vickllny.zz.app.security;

/**
 * 当前线程用户上下文持有器。
 */
public final class UserContextHolder {

    private static final ThreadLocal<JwtUserContext> CONTEXT = new ThreadLocal<>();

    private UserContextHolder() {
    }

    public static void set(JwtUserContext userContext) {
        CONTEXT.set(userContext);
    }

    public static JwtUserContext get() {
        return CONTEXT.get();
    }

    public static Long getUserId() {
        JwtUserContext userContext = CONTEXT.get();
        return userContext == null ? null : userContext.getUserId();
    }

    public static void clear() {
        CONTEXT.remove();
    }
}
