package com.vickllny.zz.config;

import com.vickllny.zz.app.properties.JwtProperties;
import com.vickllny.zz.app.properties.SecurityProperties;
import com.vickllny.zz.app.security.JwtAuthInterceptor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置。
 */
@Configuration
@EnableConfigurationProperties({JwtProperties.class, SecurityProperties.class})
public class AppWebMvcConfig implements WebMvcConfigurer {

    private final JwtAuthInterceptor jwtAuthInterceptor;

    public AppWebMvcConfig(JwtAuthInterceptor jwtAuthInterceptor) {
        this.jwtAuthInterceptor = jwtAuthInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtAuthInterceptor)
            .addPathPatterns("/app/api/v1/**")
            .excludePathPatterns("/app/api/v1/auth/**");
    }
}
