package com.rpg.lab.config;

import com.rpg.lab.exception.UnauthenticatedException;

public record PlayerContext(
        Long playerId,
        boolean admin
) {

    public Long requirePlayerId() {
        if (playerId == null) {
            throw new UnauthenticatedException("Authentication required");
        }
        return playerId;
    }

    public boolean canAccess(Long ownerId) {
        return admin || (playerId != null && playerId.equals(ownerId));
    }
}
