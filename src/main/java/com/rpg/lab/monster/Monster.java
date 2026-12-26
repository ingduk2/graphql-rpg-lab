package com.rpg.lab.monster;

import com.rpg.lab.exception.InvalidInputException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "monsters")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Monster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private int hp;

    @Column(nullable = false)
    private int maxHp;

    @Column(nullable = false)
    private int attackPower;

    @Column(nullable = false)
    private int expReward;

    public static Monster create(
            String name,
            int hp,
            int attackPower,
            int expReward
    ) {
        Monster monster = new Monster();
        monster.apply(name, hp, attackPower, expReward);
        return monster;
    }

    public void update(String name, int hp, int attackPower, int expReward) {
        apply(name, hp, attackPower, expReward);
    }

    private void apply(String name, int hp, int attackPower, int expReward) {
        if (name == null || name.isBlank()) {
            throw new InvalidInputException("Monster name must not be blank");
        }
        if (hp < 1) {
            throw new InvalidInputException("Monster hp must be at least 1: " + hp);
        }
        if (attackPower < 0) {
            throw new InvalidInputException("Monster attackPower must not be negative: " + attackPower);
        }
        if (expReward < 0) {
            throw new InvalidInputException("Monster expReward must not be negative: " + expReward);
        }
        this.name = name;
        this.hp = hp;
        this.maxHp = hp;
        this.attackPower = attackPower;
        this.expReward = expReward;
    }
}
