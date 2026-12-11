package com.rpg.lab.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties("rpg.jwt")
public record JwtProperties(
        String secret,
        Duration expiration
) {
}
