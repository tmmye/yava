package com.ndagani.agrovet.backoffice.config;

import com.ndagani.agrovet.core.config.CoreConfig;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(CoreConfig.class)
@ComponentScan(basePackages = "com.ndagani.agrovet.backoffice")
public class BackOfficeConfig {
}
