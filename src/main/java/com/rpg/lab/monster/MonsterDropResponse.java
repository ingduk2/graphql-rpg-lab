package com.rpg.lab.monster;

public record MonsterDropResponse(
        Long id,
        Long monsterId,
        String monsterName,
        String itemName,
        double dropRate
) {
    public static MonsterDropResponse from(MonsterDrop drop) {
        return new MonsterDropResponse(
                drop.getId(),
                drop.getMonster().getId(),
                drop.getMonster().getName(),
                drop.getItem().getName(),
                drop.getDropRate()
        );
    }
}
