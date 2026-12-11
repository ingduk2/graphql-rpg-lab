package com.rpg.lab.auth;

import com.rpg.lab.config.AdminProperties;
import com.rpg.lab.player.Player;
import com.rpg.lab.player.PlayerRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "rpg.admin.enabled", havingValue = "true")
public class AdminAccountInitializer implements ApplicationRunner {

    private final PlayerRepository playerRepository;
    private final PasswordEncoder passwordEncoder;
    private final AdminProperties adminProperties;

    @Override
    public void run(@NonNull ApplicationArguments args) {
        initialize();
    }

    public void initialize() {
        String name = adminProperties.name();
        String password = adminProperties.password();

        if (playerRepository.existsByName(name)) {
            return;
        }

        playerRepository.save(Player.createAdmin(name, passwordEncoder.encode(password)));
    }
}
