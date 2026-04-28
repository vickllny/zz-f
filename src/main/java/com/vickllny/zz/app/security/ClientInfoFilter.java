package com.vickllny.zz.app.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * 客户端信息过滤器，负责写入请求上下文。
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class ClientInfoFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
        throws ServletException, IOException {
        try {
            ClientInfoHolder.set(ClientInfo.builder()
                .ip(resolveClientIp(request))
                .userAgent(defaultString(request.getHeader("User-Agent")))
                .deviceId(firstNotBlank(request.getHeader("X-Device-Id"), request.getParameter("deviceId")))
                .platform(firstNotBlank(request.getHeader("X-Platform"), request.getParameter("platform")))
                .build());
            filterChain.doFilter(request, response);
        } finally {
            ClientInfoHolder.clear();
        }
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null) {
            String[] values = forwardedFor.split(",");
            for (String value : values) {
                String ip = value.trim();
                if (!ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
                    return ip;
                }
            }
        }
        String[] headers = {"X-Real-IP", "Proxy-Client-IP"};
        for (String header : headers) {
            String value = request.getHeader(header);
            if (value != null && !value.isBlank() && !"unknown".equalsIgnoreCase(value)) {
                return value.trim();
            }
        }
        return request.getRemoteAddr();
    }

    private String firstNotBlank(String first, String second) {
        if (first != null && !first.isBlank()) {
            return first;
        }
        return defaultString(second);
    }

    private String defaultString(String value) {
        return value == null ? "" : value;
    }
}
