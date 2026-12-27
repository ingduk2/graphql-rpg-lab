package com.rpg.lab.monster;

public record MonsterInput(
        String name,
        int hp,
        int attackPower,
        int expReward
) {
}
