package com.rpg.lab.monster;

import com.rpg.lab.exception.EntityNotFoundException;
import com.rpg.lab.player.Player;
import com.rpg.lab.player.PlayerReader;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MonsterService {

    private final MonsterRepository monsterRepository;
    private final MonsterDropRepository monsterDropRepository;
    private final PlayerReader playerReader;
    private final MonsterScaler monsterScaler;

    public List<Monster> getMonsters() {
        return monsterRepository.findAll();
    }

    public MonsterResponse getMonster(Long id, Long playerId) {
        Monster monster = monsterRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Monster not found: " + id));
        Player player = playerReader.getById(playerId);

        ScaledMonster scaledMonster = monsterScaler.scale(monster, player.getLevel());

        return MonsterResponse.from(monster, scaledMonster);
    }

    @Transactional
    public Monster createMonster(MonsterInput input) {
        Monster monster = Monster.create(input.name(), input.hp(), input.attackPower(), input.expReward());
        return monsterRepository.save(monster);
    }

    @Transactional
    public Monster updateMonster(Long id, MonsterInput input) {
        Monster monster = monsterRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Monster not found: " + id));
        monster.update(input.name(), input.hp(), input.attackPower(), input.expReward());
        return monster;
    }

    @Transactional(readOnly = true)
    public List<MonsterDropResponse> getMonsterDrops() {
        return monsterDropRepository.findAllWithMonsterAndItem().stream()
                .map(MonsterDropResponse::from)
                .toList();
    }

    @Transactional
    public MonsterDropResponse updateDropRate(Long monsterDropId, double dropRate) {
        MonsterDrop drop = monsterDropRepository.findById(monsterDropId)
                .orElseThrow(() -> new EntityNotFoundException("MonsterDrop not found: " + monsterDropId));

        drop.changeDropRate(dropRate);

        return MonsterDropResponse.from(drop);
    }
}
