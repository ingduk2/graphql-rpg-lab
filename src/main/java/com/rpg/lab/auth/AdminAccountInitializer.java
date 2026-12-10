package com.rpg.lab.auth;

import com.rpg.lab.player.Player;
import com.rpg.lab.player.PlayerRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "rpg.admin.enabled", havingValue = "true")
public class AdminAccountInitializer implements ApplicationRunner {

    private final PlayerRepository playerRepository;
    private final PasswordEncoder passwordEncoder;
    private final String name;
    private final String password;

    public AdminAccountInitializer(
            PlayerRepository playerRepository,
            PasswordEncoder passwordEncoder,
            @Value("${rpg.admin.name}") String name,
            @Value("${rpg.admin.password}") String password
    ) {
        this.playerRepository = playerRepository;
        this.passwordEncoder = passwordEncoder;
        this.name = name;
        this.password = password;
    }

    @Override
    public void run(@NonNull ApplicationArguments args) {
        initialize();
    }

    public void initialize() {
        if (playerRepository.existsByName(name)) {
            return;
        }
        playerRepository.save(Player.createAdmin(name, passwordEncoder.encode(password)));
    }
}
