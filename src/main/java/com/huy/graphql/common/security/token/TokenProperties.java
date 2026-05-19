package com.huy.graphql.common.security.token;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "app.token")
public record TokenProperties(
        String secret,
        Duration otpTtl,
        Duration refreshOtpTtl,
        Duration accessTtl,
        Duration refreshTtl
) {
}
