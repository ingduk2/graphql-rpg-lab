package com.rpg.lab.achievement;

import java.util.Map;

public record AchievementResponse(
        Long id,
        String title,
        String description,
        boolean unlocked,
        Map<AchievementType, Integer> currentCounts
) {
    public static AchievementResponse of(
            Achievement achievement,
            Map<AchievementType, Integer> currentCounts,
            boolean unlocked
    ) {
        return new AchievementResponse(
                achievement.getId(),
                achievement.getTitle(),
                achievement.getDescription(),
                unlocked,
                currentCounts
        );
    }
}
