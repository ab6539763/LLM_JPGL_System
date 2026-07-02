package com.aitrain.platform.auth;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

import com.aitrain.platform.auth.infrastructure.security.JwtProperties;

/**
 * 认证授权模块自动配置。
 */
@Configuration
@ComponentScan(basePackages = "com.aitrain.platform.auth")
@EnableConfigurationProperties(JwtProperties.class)
public class AuthAutoConfiguration {
}
