package com.aitrain.platform.common.infrastructure.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis Mapper 扫描配置。
 */
@Configuration
@MapperScan("com.aitrain.platform")
public class MapperScanConfig {
}
