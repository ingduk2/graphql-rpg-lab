package com.rpg.lab.achievement;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsData;
import com.netflix.graphql.dgs.DgsDataFetchingEnvironment;
import com.netflix.graphql.dgs.DgsQuery;
import com.netflix.graphql.dgs.context.DgsContext;
import com.rpg.lab.config.PlayerContext;
import lombok.RequiredArgsConstructor;
import org.dataloader.DataLoader;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@DgsComponent
@RequiredArgsConstructor
public class AchievementDataFetcher {

    private final AchievementService achievementService;

    @DgsQuery
    public List<AchievementResponse> myAchievements(DgsDataFetchingEnvironment dfe) {
        PlayerContext context = DgsContext.getCustomContext(dfe);
        return achievementService.getMyAchievements(context.requirePlayerId());
    }

    @DgsData(parentType = "AchievementResponse", field = "conditions")
    public CompletableFuture<List<AchievementConditionResponse>> conditions(DgsDataFetchingEnvironment dfe) {
        AchievementResponse achievement = dfe.getSource();
        DataLoader<Long, List<AchievementCondition>> loader = dfe.getDataLoader("achievementConditions");

        return loader.load(achievement.id())
                .thenApply(conditions -> conditions.stream()
                        .map(c -> AchievementConditionResponse.of(
                                c,
                                achievement.currentCounts().getOrDefault(c.getType(), 0)
                        ))
                        .toList());
    }
}
