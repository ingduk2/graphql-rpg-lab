package com.rpg.lab.player;

import com.netflix.graphql.dgs.*;
import com.netflix.graphql.dgs.context.DgsContext;
import com.rpg.lab.config.PlayerContext;
import com.rpg.lab.exception.ForbiddenException;
import com.rpg.lab.inventory.InventoryResponse;
import lombok.RequiredArgsConstructor;
import org.dataloader.DataLoader;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@DgsComponent
@RequiredArgsConstructor
public class PlayerDataFetcher {

    private final PlayerService playerService;

    @DgsQuery
    @PreAuthorize("hasRole('ADMIN')")
    public List<PlayerResponse> players() {
        return playerService.getPlayers();
    }

    @DgsData(parentType = "Player", field = "gold")
    public Integer gold(DgsDataFetchingEnvironment dfe) {
        PlayerResponse player = dfe.getSource();
        requireOwnerOrAdmin(dfe, player.id());
        return player.gold();
    }

    @DgsData(parentType = "Player", field = "inventory")
    public CompletableFuture<InventoryResponse> inventory(DgsDataFetchingEnvironment dfe) {
        PlayerResponse player = dfe.getSource();
        requireOwnerOrAdmin(dfe, player.id());
        DataLoader<Long, InventoryResponse> dataLoader = dfe.getDataLoader("inventories");
        return dataLoader.load(player.id());
    }

    @DgsQuery
    public PlayerResponse player(@InputArgument Long id) {
        return playerService.getPlayer(id);
    }

    @DgsQuery
    public List<LeaderboardEntry> leaderboard(
            @InputArgument Integer limit,
            @InputArgument LeaderboardSortBy sortBy
    ) {
        int effectiveLimit = limit != null ? limit : 10;
        LeaderboardSortBy effectiveSortBy = sortBy != null ? sortBy : LeaderboardSortBy.LEVEL;
        return playerService.getLeaderboard(effectiveLimit, effectiveSortBy);
    }

    @DgsMutation
    public PlayerResponse createPlayer(@InputArgument CreatePlayerInput input) {
        return playerService.createPlayer(input.name(), input.password());
    }

    private void requireOwnerOrAdmin(DgsDataFetchingEnvironment dfe, Long ownerId) {
        PlayerContext context = DgsContext.getCustomContext(dfe);
        if (!context.canAccess(ownerId)) {
            throw new ForbiddenException("Not allowed to read private fields of player " + ownerId);
        }
    }
}
