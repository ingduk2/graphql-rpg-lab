package com.rpg.lab.player;

import com.rpg.lab.exception.InsufficientGoldException;
import com.rpg.lab.exception.InvalidInputException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Objects;

@Entity
@Table(name = "players")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Player {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String password;   // 해시만 저장

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private PlayerRole role;

    @Column(nullable = false)
    private int level;

    @Column(nullable = false)
    private int hp;

    @Column(nullable = false)
    private int maxHp;

    // Stats
    @Column(nullable = false)
    private int attack;

    @Column(nullable = false)
    private int defense;

    @Column(nullable = false)
    private int speed;

    @Column(nullable = false)
    private int exp;

    @Column(nullable = false)
    private int killCount;

    @Column(nullable = false)
    private int gold;

    public static Player create(String name, String encodedPassword) {
        Player player = new Player();
        player.name = Objects.requireNonNull(name);
        player.password = Objects.requireNonNull(encodedPassword);
        player.role =PlayerRole.PLAYER;
        player.level = PlayerDefaults.LEVEL;
        player.hp = PlayerDefaults.HP;
        player.maxHp = PlayerDefaults.MAX_HP;
        player.attack = PlayerDefaults.ATTACK;
        player.defense = PlayerDefaults.DEFENSE;
        player.speed = PlayerDefaults.SPEED;
        player.exp = PlayerDefaults.EXP;
        player.killCount = 0;
        player.gold = 0;
        return player;
    }

    public static Player createAdmin(String name, String encodedPassword) {
        Player admin = create(name, encodedPassword);
        admin.role = PlayerRole.ADMIN;
        return admin;
    }

    public boolean isAdmin() {
        return role == PlayerRole.ADMIN;
    }

    public boolean matchesPassword(String rawPassword, PasswordEncoder encoder) {
        return encoder.matches(rawPassword, this.password);
    }

    public void syncHp(int hp) {
        this.hp = hp;
    }

    public void increaseKillCount() {
        this.killCount++;
    }

    public int gainExp(int amount) {
        this.exp += amount;
        int levelUps = 0;
        while (this.exp >= expToNextLevel()) {
            this.exp -= expToNextLevel();
            levelUp();
            levelUps++;
        }
        return levelUps;
    }

    public void gainGold(int amount) {
        if (amount < 0) {
            throw new InvalidInputException("Gold amount must not be negative: " + amount);
        }

        try {
            this.gold = Math.addExact(this.gold, amount);
        } catch (ArithmeticException e) {
            throw new InvalidInputException("Gold overflow: " + this.gold + " + " + amount);
        }
    }

    public void spendGold(int amount) {
        if (this.gold < amount) {
            throw new InsufficientGoldException("Not enough gold: have " + this.gold + ", need " + amount);
        }

        this.gold -= amount;
    }

    public int expToNextLevel() {
        return PlayerDefaults.EXP_BASE + PlayerDefaults.EXP_STEP * (this.level - 1);
    }

    public int heal(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("heal amount must be positive: " + amount);
        }

        int before = this.hp;
        this.hp = Math.min(this.maxHp, this.hp + amount);
        return this.hp - before;
    }

    private void levelUp() {
        this.level += 1;
        this.maxHp += PlayerDefaults.LEVEL_UP_HP_BONUS;
        this.hp = this.maxHp;
        this.attack += PlayerDefaults.LEVEL_UP_ATTACK_BONUS;
        this.defense += PlayerDefaults.LEVEL_UP_DEFENSE_BONUS;
        this.speed += PlayerDefaults.LEVEL_UP_SPEED_BONUS;
    }
}
