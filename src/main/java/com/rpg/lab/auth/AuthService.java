package com.rpg.lab.auth;

import com.rpg.lab.exception.InvalidCredentialsException;
import com.rpg.lab.player.Player;
import com.rpg.lab.player.PlayerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {

    private final PlayerRepository playerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenIssuer jwtTokenIssuer;

    public LoginResponse login(String name, String rawPassword) {
        Player player = playerRepository.findByName(name)
                .filter(p -> p.matchesPassword(rawPassword, passwordEncoder))
                .orElseThrow(() -> new InvalidCredentialsException("Invalid credentials: " + name));

        return new LoginResponse(jwtTokenIssuer.issue(player), player.getId());
    }
}
