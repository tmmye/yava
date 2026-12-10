package com.ndagani.agrovet.core.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@ComponentScan(basePackages = "com.ndagani.agrovet.core")
@EnableTransactionManagement
@Import({DataSourceConfig.class, SecurityConfig.class})
public class CoreConfig {
}
