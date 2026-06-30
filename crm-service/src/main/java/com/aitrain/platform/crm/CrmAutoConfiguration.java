package com.aitrain.platform.crm;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@ComponentScan(basePackages = "com.aitrain.platform.crm")
@EnableScheduling
public class CrmAutoConfiguration {
}
