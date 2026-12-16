package com.rpg.lab.config;

import com.rpg.lab.exception.UnauthenticatedException;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.graphql.server.*;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class WebSocketAuthInterceptor implements WebSocketGraphQlInterceptor {

    public static final String PLAYER_ID = "playerId";

    private final JwtDecoder jwtDecoder;

    @Override
    public @NonNull Mono<Object> handleConnectionInitialization(@NonNull WebSocketSessionInfo sessionInfo, Map<String, Object> payload) {
        Object token = payload.get("token");
        if (!(token instanceof String value)) {
            return Mono.error(new UnauthenticatedException("WebSocket token required"));
        }
        try {
            Jwt jwt = jwtDecoder.decode(value);                    // 위조/만료면 여기서 예외
            sessionInfo.getAttributes().put(PLAYER_ID, Long.valueOf(jwt.getSubject()));
            return Mono.just(payload);
        } catch (JwtException e) {
            return Mono.error(new UnauthenticatedException("Invalid WebSocket token"));
        }
    }

    @Override
    public @NonNull Mono<WebGraphQlResponse> intercept(@NonNull WebGraphQlRequest request, @NonNull Chain chain) {
        if (request instanceof WebSocketGraphQlRequest wsRequest) {
            Object playerId = wsRequest.getSessionInfo().getAttributes().get(PLAYER_ID);
            if (playerId != null) {
                request.configureExecutionInput((input, builder) ->
                        builder.graphQLContext(Map.of(PLAYER_ID, playerId)).build());
            }
        }
        return chain.next(request);
    }
}
