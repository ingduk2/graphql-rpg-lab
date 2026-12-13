package com.rpg.lab.config;

import com.netflix.graphql.dgs.context.DgsCustomContextBuilder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
public class PlayerContextBuilder implements DgsCustomContextBuilder<PlayerContext> {

    @Override
    public PlayerContext build() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof JwtAuthenticationToken token) {
            return new PlayerContext(Long.valueOf(token.getToken().getSubject()));
        }
        return new PlayerContext(null);
    }
}
