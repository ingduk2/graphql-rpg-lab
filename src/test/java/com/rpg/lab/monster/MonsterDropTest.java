package com.rpg.lab.monster;

import com.rpg.lab.exception.InvalidInputException;
import com.rpg.lab.fixture.ItemFixture;
import com.rpg.lab.fixture.MonsterFixture;
import com.rpg.lab.item.Item;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MonsterDropTest {

    private final Monster slime = MonsterFixture.createSlime();
    private final Item sword = ItemFixture.createSwordItem();

    @Nested
    class Create {

        @Test
        @DisplayName("0.0과 1.0 경계값으로 생성할 수 있다")
        void test1() {
            assertThat(MonsterDrop.create(slime, sword, 0.0).getDropRate()).isEqualTo(0.0);
            assertThat(MonsterDrop.create(slime, sword, 1.0).getDropRate()).isEqualTo(1.0);
        }

        @Test
        @DisplayName("범위를 벗어나거나 NaN이면 InvalidInputException")
        void test2() {
            assertThatThrownBy(() -> MonsterDrop.create(slime, sword, -0.1)).isInstanceOf(InvalidInputException.class);
            assertThatThrownBy(() -> MonsterDrop.create(slime, sword, 1.1)).isInstanceOf(InvalidInputException.class);
            assertThatThrownBy(() -> MonsterDrop.create(slime, sword, Double.NaN)).isInstanceOf(InvalidInputException.class);
        }
    }

    @Nested
    class ChangeDropRate {

        @Test
        @DisplayName("드랍률을 변경할 수 있다")
        void test1() {
            MonsterDrop drop = MonsterDrop.create(slime, sword, 0.5);

            drop.changeDropRate(0.2);

            assertThat(drop.getDropRate()).isEqualTo(0.2);
        }

        @Test
        @DisplayName("범위를 벗어나게 변경하면 예외이고 기존 값이 유지된다")
        void test2() {
            MonsterDrop drop = MonsterDrop.create(slime, sword, 0.5);

            assertThatThrownBy(() -> drop.changeDropRate(2.0)).isInstanceOf(InvalidInputException.class);
            assertThat(drop.getDropRate()).isEqualTo(0.5);
        }
    }
}