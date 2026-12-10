package com.ndagani.agrovet.pos.config;

import com.ndagani.agrovet.core.config.CoreConfig;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(CoreConfig.class)
@ComponentScan(basePackages = "com.ndagani.agrovet.pos")
public class PosConfig {
    // Imports CoreConfig and registers POS controllers as beans.
}
