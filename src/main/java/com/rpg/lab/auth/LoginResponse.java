package com.rpg.lab.auth;

public record LoginResponse(
        String token,
        Long playerId
) {
}
