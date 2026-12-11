package com.rpg.lab.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "prg.admin")
public record AdminProperties(
        boolean enabled,
        String name,
        String password
) {
}
