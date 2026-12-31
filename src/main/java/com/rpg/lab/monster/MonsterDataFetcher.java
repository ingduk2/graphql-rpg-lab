package com.rpg.lab.monster;

import com.netflix.graphql.dgs.*;
import com.netflix.graphql.dgs.context.DgsContext;
import com.rpg.lab.config.PlayerContext;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@DgsComponent
@RequiredArgsConstructor
public class MonsterDataFetcher {

    private final MonsterService monsterService;

    @DgsQuery
    public List<MonsterResponse> monsters() {
        List<Monster> monsters = monsterService.getMonsters();

        return monsters.stream()
                .map(MonsterResponse::from)
                .toList();
    }

    @DgsQuery
    public MonsterResponse monster(
            @InputArgument Long id,
            DgsDataFetchingEnvironment dfe
    ) {
        PlayerContext context = DgsContext.getCustomContext(dfe);

        return monsterService.getMonster(id, context.requirePlayerId());
    }

    @DgsMutation
    @PreAuthorize("hasRole('ADMIN')")
    public MonsterResponse createMonster(@InputArgument MonsterInput input) {
        Monster monster = monsterService.createMonster(input);
        return MonsterResponse.from(monster);
    }

    @DgsMutation
    @PreAuthorize("hasRole('ADMIN')")
    public MonsterResponse updateMonster(@InputArgument Long id, @InputArgument MonsterInput input) {
        Monster monster = monsterService.updateMonster(id, input);
        return MonsterResponse.from(monster);
    }

    @DgsQuery
    @PreAuthorize("hasRole('ADMIN')")
    public List<MonsterDropResponse> monsterDrops() {
        return monsterService.getMonsterDrops();
    }

    @DgsMutation
    @PreAuthorize("hasRole('ADMIN')")
    public MonsterDropResponse updateDropRate(
            @InputArgument Long monsterDropId,
            @InputArgument Double dropRate
    ) {
        return monsterService.updateDropRate(monsterDropId, dropRate);
    }
}
