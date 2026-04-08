package com.zekai.aidemo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Arrays;

/**
 * 跨域配置类 SpringBoot框架配置前后端跨域问题的解决方案
 */
@Configuration
public class CorsConfig {

    /**
     * 方案1：使用 CorsFilter 配置跨域（推荐）
     */
    @Bean
    public CorsFilter corsFilter() {
        // 配置通过请求的信息
        CorsConfiguration config = new CorsConfiguration();

        // 允许的域名，* 表示所有，生产环境建议指定具体域名
        config.setAllowedOriginPatterns(Arrays.asList("*"));
        // 允许的请求头
        config.setAllowedHeaders(Arrays.asList("*"));
        // 允许的请求方法
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        // 允许携带凭证（如Cookie）
        config.setAllowCredentials(true);
        // 预检请求的有效期，单位秒
        config.setMaxAge(3600L);

        // 暴露的响应头
        config.setExposedHeaders(Arrays.asList("Authorization", "Content-Type"));

        // 注册跨域配置
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return new CorsFilter(source);
    }
}