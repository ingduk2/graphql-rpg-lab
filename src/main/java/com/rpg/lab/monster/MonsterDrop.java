package com.rpg.lab.monster;

import com.rpg.lab.exception.InvalidInputException;
import com.rpg.lab.item.Item;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Objects;

@Entity
@Table(name = "monster_drops")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MonsterDrop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "monster_id")
    private Monster monster;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id")
    private Item item;

    @Column(nullable = false)
    private double dropRate;

    public static MonsterDrop create(
            Monster monster,
            Item item,
            double dropRate
    ) {
        MonsterDrop monsterDrop = new MonsterDrop();
        monsterDrop.monster = Objects.requireNonNull(monster);
        monsterDrop.item = Objects.requireNonNull(item);
        monsterDrop.changeDropRate(dropRate);
        return monsterDrop;
    }

    public void changeDropRate(double dropRate) {
        if (!(dropRate >= 0.0 && dropRate <= 1.0)) {
            throw new InvalidInputException("Drop rate must be between 0.0 and 1.0: " + dropRate);
        }
        this.dropRate = dropRate;
    }
}
