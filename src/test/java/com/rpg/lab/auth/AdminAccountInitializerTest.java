package com.rpg.lab.auth;

import com.rpg.lab.config.AdminProperties;
import com.rpg.lab.player.PlayerRepository;
import com.rpg.lab.testsupport.IntegrationTest;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;

import static org.assertj.core.api.Assertions.assertThat;

@IntegrationTest
@RequiredArgsConstructor
class AdminAccountInitializerTest {

    private final PlayerRepository playerRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthService authService;
    private final JwtDecoder jwtDecoder;

    @Test
    @DisplayName("어드민 계정이 ADMIN 역할로 생성되고, 로그인하면 role=ADMIN 토큰이 발급된다")
    void test1() {
        AdminAccountInitializer sut = initializer("admin", "admin1234");

        sut.initialize();

        LoginResponse login = authService.login("admin", "admin1234");
        assertThat(jwtDecoder.decode(login.token()).getClaimAsString("role")).isEqualTo("ADMIN");
    }

    @Test
    @DisplayName("이미 같은 이름이 있으면 다시 만들지 않는다")
    void test2() {
        AdminAccountInitializer sut = initializer("admin", "admin1234");

        sut.initialize();
        sut.initialize();

        assertThat(playerRepository.findByName("admin")).isPresent();   // 중복이면 unique 위반으로 예외
    }

    private AdminAccountInitializer initializer(String name, String password) {
        AdminProperties adminProperties = new AdminProperties(true, name, password);
        return new AdminAccountInitializer(playerRepository, passwordEncoder, adminProperties);
    }
}