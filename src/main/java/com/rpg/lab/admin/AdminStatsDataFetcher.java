package com.rpg.lab.admin;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsData;
import com.netflix.graphql.dgs.DgsQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@DgsComponent
@RequiredArgsConstructor
public class AdminStatsDataFetcher {

    private final AdminStatsService adminStatsService;

    @DgsQuery
    @PreAuthorize("hasRole('ADMIN')")
    public AdminStats adminStats() {
        return new AdminStats();
    }

    @DgsData(parentType = "AdminStats", field = "playerCount")
    public long playerCount() {
        return adminStatsService.playerCount();
    }

    @DgsData(parentType = "AdminStats", field = "totalKills")
    public long totalKills() {
        return adminStatsService.totalKills();
    }

    @DgsData(parentType = "AdminStats", field = "levelDistribution")
    public List<LevelCount> levelDistribution() {
        return adminStatsService.levelDistribution();
    }

    @DgsData(parentType = "AdminStats", field = "itemOwnership")
    public List<ItemOwnership> itemOwnership() {
        return adminStatsService.itemOwnership();
    }
}
