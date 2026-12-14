package com.rpg.lab.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "rpg.admin")
public record AdminProperties(
        boolean enabled,
        @NotBlank String name,
        @NotBlank String password
) {
}
