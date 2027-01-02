package com.rpg.lab.admin;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsMutation;
import com.netflix.graphql.dgs.InputArgument;
import com.rpg.lab.player.PlayerResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;

@DgsComponent
@RequiredArgsConstructor
public class AdminPlayerDataFetcher {

    private final AdminPlayerService adminPlayerService;

    @DgsMutation
    @PreAuthorize("hasRole('ADMIN')")
    public PlayerResponse grantGold(
            @InputArgument Long playerId,
            @InputArgument Integer amount
    ) {
        return adminPlayerService.grantGold(playerId, amount);
    }

    @DgsMutation
    @PreAuthorize("hasRole('ADMIN')")
    public PlayerResponse grantItem(
            @InputArgument Long playerId,
            @InputArgument Long itemId,
            @InputArgument Integer quantity
    ) {
        return adminPlayerService.grantItem(playerId, itemId, quantity);
    }
}
