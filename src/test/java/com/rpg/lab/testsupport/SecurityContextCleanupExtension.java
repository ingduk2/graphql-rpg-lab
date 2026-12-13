package com.rpg.lab.testsupport;

import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.springframework.security.core.context.SecurityContextHolder;

public class SecurityContextCleanupExtension implements AfterEachCallback {
    @Override
    public void afterEach(@NonNull ExtensionContext context) {
        SecurityContextHolder.clearContext();
    }
}
