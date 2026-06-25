package com.aitrain.platform.common;

import com.aitrain.platform.common.tenant.TenantProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * 平台通用模块自动配置。
 */
@Configuration
@ComponentScan(basePackages = "com.aitrain.platform.common")
@EnableConfigurationProperties(TenantProperties.class)
public class CommonAutoConfiguration {
}
