package com.rpg.lab.testsupport;

import com.rpg.lab.auth.JwtTokenIssuer;
import com.rpg.lab.player.Player;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class TestAuth {

    private final JwtTokenIssuer jwtTokenIssuer;
    private final JwtDecoder jwtDecoder;

    /**
     * DgsQueryExecutor 는 HTTP 필터 체인을 거치지 않으므로,
     * Bearer 토큰 필터가 하던 일(토큰 검증 → SecurityContext 저장)을 대신한다.
     */
    public void loginAs(Player player) {
        Jwt jwt = jwtDecoder.decode(jwtTokenIssuer.issue(player));
        Authentication auth = new JwtAuthenticationToken(
                jwt, List.of(new SimpleGrantedAuthority("ROLE_" + player.getRole().name())));
        SecurityContextHolder.getContext().setAuthentication(auth);
    }
}
