package com.example.seckill.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "seckill.rate-limit")
@Data
public class RateLimitConfig {

    private int qps = 100;
}