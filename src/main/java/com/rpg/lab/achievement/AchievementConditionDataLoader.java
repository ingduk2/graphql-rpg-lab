package com.rpg.lab.achievement;

import com.netflix.graphql.dgs.DgsDataLoader;
import org.dataloader.MappedBatchLoader;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.stream.Collectors;

@DgsDataLoader(name = "achievementConditions")
public class AchievementConditionDataLoader implements MappedBatchLoader<Long, List<AchievementCondition>> {

    private final AchievementConditionRepository achievementConditionRepository;

    public AchievementConditionDataLoader(AchievementConditionRepository achievementConditionRepository) {
        this.achievementConditionRepository = achievementConditionRepository;
    }

    @Override
    public @NonNull CompletionStage<Map<Long, List<AchievementCondition>>> load(@NonNull Set<Long> achievementIds) {
        Map<Long, List<AchievementCondition>> grouped = achievementConditionRepository
                .findAllByAchievementIdIn(achievementIds).stream()
                .collect(Collectors.groupingBy(c -> c.getAchievement().getId()));
        achievementIds.forEach(id -> grouped.putIfAbsent(id, List.of()));
        return CompletableFuture.completedFuture(grouped);
    }
}
