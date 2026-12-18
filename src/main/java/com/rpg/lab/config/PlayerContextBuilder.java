package com.rpg.lab.config;

import com.netflix.graphql.dgs.context.DgsCustomContextBuilder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class PlayerContextBuilder implements DgsCustomContextBuilder<PlayerContext> {

    @Override
    public PlayerContext build() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof JwtAuthenticationToken token) {
            boolean admin = isAdmin(token);

            return new PlayerContext(Long.valueOf(token.getToken().getSubject()), admin);
        }

        return new PlayerContext(null, false);
    }

    private static boolean isAdmin(JwtAuthenticationToken token) {
        return token.getAuthorities().stream()
                .anyMatch(
                        a -> Objects.requireNonNull(a.getAuthority()).equalsIgnoreCase("ROLE_ADMIN")
                );
    }
}
