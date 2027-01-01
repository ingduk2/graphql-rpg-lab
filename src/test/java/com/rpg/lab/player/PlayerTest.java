package com.rpg.lab.player;

import com.rpg.lab.exception.InsufficientGoldException;
import com.rpg.lab.exception.InvalidInputException;
import com.rpg.lab.fixture.PlayerFixture;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PlayerTest {

    @Nested
    class GainExp {

        @Test
        @DisplayName("레벨업 기준치 미만이면 레벨이 유지된다")
        void test1() {
            Player player = PlayerFixture.create();

            player.gainExp(50);

            assertThat(player.getLevel()).isEqualTo(1);
            assertThat(player.getExp()).isEqualTo(50);
        }

        @Test
        @DisplayName("기준치 이상이면 레벨업하고 초과 경험치는 이월된다")
        void test2() {
            Player player = PlayerFixture.create();

            player.gainExp(150);

            assertThat(player.getLevel()).isEqualTo(2);
            assertThat(player.getExp()).isEqualTo(50);
        }

        @Test
        @DisplayName("레벨업 시 스탯이 상승하고 HP가 풀피로 회복된")
        void test3() {
            Player player = PlayerFixture.create();
            int beforeAttack = player.getAttack();

            player.gainExp(100);

            assertThat(player.getAttack()).isEqualTo(beforeAttack + PlayerDefaults.LEVEL_UP_ATTACK_BONUS);
            assertThat(player.getHp()).isEqualTo(player.getMaxHp());
        }

        @Test
        @DisplayName("연속 레벨업이 가능하다")
        void test4() {
            Player player = PlayerFixture.create();

            int levelUps = player.gainExp(350);

            assertThat(levelUps).isEqualTo(2);
            assertThat(player.getLevel()).isEqualTo(3);
        }

        @Test
        @DisplayName("레벨이 오를수록 필요 경험치는 늘어나지만 레벨당 증가폭은 일정하다")
        void test5() {
            Player player = PlayerFixture.create();
            int lv1 = player.expToNextLevel();
            player.gainExp(lv1);
            int lv2 = player.expToNextLevel();
            player.gainExp(lv2);
            int lv3 = player.expToNextLevel();

            assertThat(lv2).isGreaterThan(lv1);
            assertThat(lv3 - lv2).isEqualTo(lv2 - lv1);
        }
    }

    @Nested
    class IncreaseKillCount {

        @Test
        @DisplayName("처치 시 killCount 가 1 증가한다")
        void test1() {
            Player player = PlayerFixture.create();

            player.increaseKillCount();

            assertThat(player.getKillCount()).isEqualTo(1);
        }

        @Test
        @DisplayName("여러 번 처치하면 그만큼 누적된다")
        void test2() {
            Player player = PlayerFixture.create();

            int killCount = 10;
            for (int i = 0; i < killCount; i++) {
                player.increaseKillCount();
            }

            assertThat(player.getKillCount()).isEqualTo(killCount);
        }
    }

    @Nested
    class GainGold {

        @Test
        @DisplayName("골드를 획득하면 누적된다")
        void test1() {
            Player player = PlayerFixture.create();

            player.gainGold(50);
            player.gainGold(30);

            assertThat(player.getGold()).isEqualTo(80);
        }

        @Test
        @DisplayName("골드를 지급하면 더해진다")
        void test2() {
            Player player = PlayerFixture.create();
            int before = player.getGold();

            player.gainGold(100);

            assertThat(player.getGold()).isEqualTo(before + 100);
        }

        @Test
        @DisplayName("0 지급은 허용하고 골드는 그대로다")
        void test3() {
            Player player = PlayerFixture.create();
            int before = player.getGold();

            player.gainGold(0);

            assertThat(player.getGold()).isEqualTo(before);
        }

        @Test
        @DisplayName("음수 지급은 거부하고 골드는 그대로다")
        void test4() {
            Player player = PlayerFixture.create();
            int before = player.getGold();

            assertThatThrownBy(() -> player.gainGold(-1))
                    .isInstanceOf(InvalidInputException.class);
            assertThat(player.getGold()).isEqualTo(before);
        }

        @Test
        @DisplayName("int 범위를 넘으면 거부하고 골드는 그대로다")
        void test5() {
            Player player = PlayerFixture.create();
            player.gainGold(Integer.MAX_VALUE - player.getGold());
            assertThat(player.getGold()).isEqualTo(Integer.MAX_VALUE);

            assertThatThrownBy(() -> player.gainGold(1))
                    .isInstanceOf(InvalidInputException.class);
            assertThat(player.getGold()).isEqualTo(Integer.MAX_VALUE);
        }
    }

    @Nested
    class SpendGold {

        @Test
        @DisplayName("골드가 충분하면 차감된다")
        void test1() {
            Player player = PlayerFixture.create();
            player.gainGold(100);

            player.spendGold(30);

            assertThat(player.getGold()).isEqualTo(70);
        }

        @Test
        @DisplayName("골드가 부족하면 InsufficientGoldException 이 발생한다")
        void test2() {
            Player player = PlayerFixture.create();
            player.gainGold(10);

            assertThatThrownBy(() -> player.spendGold(50))
                    .isInstanceOf(InsufficientGoldException.class);
        }

        @Test
        @DisplayName("정확히 보유한 만큼 쓰면 0이 된다")
        void test3() {
            Player player = PlayerFixture.create();
            player.gainGold(50);

            player.spendGold(50);

            assertThat(player.getGold()).isEqualTo(0);
        }
    }

    @Nested
    class Heal {

        @Test
        @DisplayName("회복하면 hp 가 오르고 실제 회복량을 반환한다")
        void test1() {
            Player player = PlayerFixture.create();
            player.syncHp(50);

            int result = player.heal(30);

            assertThat(player.getHp()).isEqualTo(80);
            assertThat(result).isEqualTo(30);
        }

        @Test
        @DisplayName("최대 hp 를 넘지 않고, 넘친 만큼은 회복량에서 빠진다")
        void test2() {
            Player player = PlayerFixture.create();
            player.syncHp(90);

            int result = player.heal(30);

            assertThat(player.getHp()).isEqualTo(player.getMaxHp());
            assertThat(result).isEqualTo(player.getMaxHp() - 90);
        }

        @Test
        @DisplayName("이미 풀피면 회복량은 0이다")
        void test3() {
            Player player = PlayerFixture.create();

            int result = player.heal(30);

            assertThat(result).isEqualTo(0);
            assertThat(player.getHp()).isEqualTo(player.getMaxHp());
        }

        @Test
        @DisplayName("회복량이 0 이하면 IllegalArgumentException")
        void test4() {
            Player player = PlayerFixture.create();

            assertThatThrownBy(() -> player.heal(0))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }
}