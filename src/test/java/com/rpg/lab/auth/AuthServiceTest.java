package com.rpg.lab.auth;

import com.rpg.lab.exception.InvalidCredentialsException;
import com.rpg.lab.player.PlayerResponse;
import com.rpg.lab.player.PlayerService;
import com.rpg.lab.testsupport.IntegrationTest;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@IntegrationTest
@RequiredArgsConstructor
class AuthServiceTest {

    private final AuthService sut;
    private final PlayerService playerService;
    private final JwtDecoder jwtDecoder;

    @Test
    @DisplayName("로그인하면 playerId를 subject로, role을 claim으로 담은 토큰이 발급된다")
    void test1() {
        PlayerResponse created = playerService.createPlayer("로그인유저", "password");

        LoginResponse result = sut.login("로그인유저", "password");

        Jwt jwt = jwtDecoder.decode(result.token());
        assertThat(jwt.getSubject()).isEqualTo(String.valueOf(created.id()));
        assertThat(jwt.getClaimAsString("role")).isEqualTo("PLAYER");
        assertThat(jwt.getExpiresAt()).isAfter(Instant.now());
    }

    @Test
    @DisplayName("비밀번호가 틀리면 InvalidCredentialsException")
    void test2() {
        playerService.createPlayer("로그인유저", "password");

        assertThatThrownBy(() -> sut.login("로그인유저", "wrong"))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    @DisplayName("없는 이름도 같은 InvalidCredentialsException (계정 존재 여부 비노출)")
    void test3() {
        assertThatThrownBy(() -> sut.login("없는유저", "password"))
                .isInstanceOf(InvalidCredentialsException.class);
    }
}