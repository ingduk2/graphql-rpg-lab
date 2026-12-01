package com.rpg.lab.achievement;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface AchievementConditionRepository extends Repository<AchievementCondition, Long> {

    @Query("SELECT c FROM AchievementCondition c WHERE c.achievement.id IN :achievementIds")
    List<AchievementCondition> findAllByAchievementIdIn(@Param("achievementIds") Collection<Long> achievementIds);
}
