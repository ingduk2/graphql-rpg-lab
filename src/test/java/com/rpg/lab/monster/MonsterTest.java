package com.rpg.lab.monster;

import com.rpg.lab.exception.InvalidInputException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;


class MonsterTest {

    @Test
    @DisplayName("생성하면 maxHp가 hp와 같다")
    void test1() {
        Monster monster = Monster.create("슬라임", 30, 5, 20);

        assertThat(monster.getMaxHp()).isEqualTo(30);
    }

    @Test
    @DisplayName("빈 이름이나 1 미만 hp, 음수 공격력/경험치는 생성할 수 없다")
    void test2() {
        assertThatThrownBy(() -> Monster.create(" ", 30, 5, 20)).isInstanceOf(InvalidInputException.class);
        assertThatThrownBy(() -> Monster.create("슬라임", 0, 5, 20)).isInstanceOf(InvalidInputException.class);
        assertThatThrownBy(() -> Monster.create("슬라임", 30, -1, 20)).isInstanceOf(InvalidInputException.class);
        assertThatThrownBy(() -> Monster.create("슬라임", 30, 5, -1)).isInstanceOf(InvalidInputException.class);
    }

    @Test
    @DisplayName("수정도 같은 검증을 거치고, 실패하면 기존 값이 유지된다")
    void test3() {
        Monster monster = Monster.create("슬라임", 30, 5, 20);

        assertThatThrownBy(() -> monster.update("슬라임", 0, 5, 20)).isInstanceOf(InvalidInputException.class);
        assertThat(monster.getHp()).isEqualTo(30);
    }
}