package com.rpg.lab.battle;

import com.rpg.lab.fixture.InventoryFixture;
import com.rpg.lab.fixture.ItemFixture;
import com.rpg.lab.fixture.MonsterFixture;
import com.rpg.lab.fixture.PlayerFixture;
import com.rpg.lab.inventory.Inventory;
import com.rpg.lab.inventory.InventoryItem;
import com.rpg.lab.item.Item;
import com.rpg.lab.item.ItemType;
import com.rpg.lab.monster.Monster;
import com.rpg.lab.player.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class BattleTest {

    private Player player;
    private Inventory inventory;
    private Monster slime;
    private Monster orc;

    @BeforeEach
    void setUp() {
        player = PlayerFixture.create();
        inventory = Inventory.create(player);
        slime = Monster.create("슬라임", 30, 5, 20);
        orc = Monster.create("오크", 100, 20, 80);
    }

    @Nested
    class Attack {

        @Test
        @DisplayName("데미지가 플레이어 공격력 이상이다")
        void test1() {
            Battle battle = attack(slime);

            assertThat(battle.getPlayerDamage()).isGreaterThanOrEqualTo(player.getAttack());
        }

        @Test
        @DisplayName("몬스터 HP 가 0이하면 처리된다")
        void test2() {
            Battle battle = attackWithHp(slime, 1);

            assertThat(battle.isMonsterDefeated()).isTrue();
            assertThat(battle.getMonsterRemainHp()).isEqualTo(0);
        }

        @Test
        @DisplayName("몬스터가 살아있으면 반격한다")
        void test3() {
            Battle battle = attack(orc);

            assertThat(battle.getMonsterDamage()).isEqualTo(orc.getAttackPower() - player.getDefense());
            assertThat(battle.getPlayerRemainHp()).isLessThan(player.getHp());
        }

        @Test
        @DisplayName("몬스터 처치시 반격하지 않는다")
        void test4() {
            Battle battle = attackWithHp(slime, 1);

            assertThat(battle.isMonsterDefeated()).isTrue();
            assertThat(battle.getMonsterDamage()).isEqualTo(0);
            assertThat(battle.getPlayerRemainHp()).isEqualTo(player.getHp());
        }

        @Test
        @DisplayName("몬스터 처치 시 경험치를 획득한다")
        void test5() {
            Battle battle = attackWithHp(slime, 1);

            assertThat(battle.isMonsterDefeated()).isTrue();
            assertThat(battle.getExpGained()).isEqualTo(20);
        }

        @Test
        @DisplayName("몬스터가 살아있으면 경험치를 획득하지 않는다")
        void test6() {
            Battle battle = attack(orc);

            assertThat(battle.isMonsterDefeated()).isFalse();
            assertThat(battle.getExpGained()).isEqualTo(0);
        }

        @Test
        @DisplayName("몬스터 처치 시 처치 메시지가 포함된다")
        void test7() {
            Battle battle = attackWithHp(slime, 1);

            assertThat(battle.getMessage()).contains("처치");
        }

        @Test
        @DisplayName("몬스터가 살아있으면 반격 메시지가 포함된다")
        void test8() {
            Battle battle = attack(orc);

            assertThat(battle.getMessage()).contains("반격");
        }

        @Test
        @DisplayName("몬스터 반격으로 플레이어가 사망하면 playerDefeated 가 true 이고 사망 메시지가 포함된다")
        void test9() {
            Monster deadlyMonster = Monster.create("보스", 9999, player.getHp() * 9999, 0);

            Battle battle = attack(deadlyMonster);

            assertThat(battle.isPlayerDefeated()).isTrue();
            assertThat(battle.getPlayerRemainHp()).isEqualTo(0);
            assertThat(battle.getMessage()).contains("사망");
        }

        @Test
        @DisplayName("몬스터 공격력이 방어력 이하여도 최소 1 데미지는 들어온다")
        void test10() {
            Monster weak = Monster.create("약한 몬스터", 100, 1, 10);

            Battle battle = attack(weak);

            assertThat(battle.getMonsterDamage()).isEqualTo(1);
        }

        @Test
        @DisplayName("플레이어 방어력이 높을수록 반격 데미지가 줄어든다")
        void test11() {
            Battle low = attack(orc);
            ReflectionTestUtils.setField(player, "defense", player.getDefense() + 3);
            Battle high = attack(orc);

            assertThat(high.getMonsterDamage()).isEqualTo(low.getMonsterDamage() - 3);
        }
    }

    @Nested
    class AttackWithItems {

        @Test
        @DisplayName("공격 아이템 보너스가 데미지에 반영된다")
        void test1() {
            Item item = ItemFixture.createCustomItemWithId("테스트 검", ItemType.WEAPON, 10, 0);
            equip(item);

            Battle battle = attack(orc);

            assertThat(battle.getPlayerDamage()).isGreaterThanOrEqualTo(player.getAttack() + 10);
        }

        @Test
        @DisplayName("방어 아이템 보너스가 몬스터 반격 데미지에 반영된다")
        void test2() {
            Item item = ItemFixture.createCustomItemWithId("테스트 갑옷", ItemType.ARMOR, 0, 5);
            equip(item);

            Battle battle = attack(orc);

            assertThat(battle.getMonsterDamage()).isEqualTo(orc.getAttackPower() - player.getDefense() - 5);
        }

        @Test
        @DisplayName("액세서리 보너스가 공격과 방어 둘 다 반영한다")
        void test3() {
            Item item = ItemFixture.createCustomItemWithId("테스트 반지", ItemType.ACCESSORY, 2, 2);
            equip(item);

            Battle battle = attack(orc);

            assertThat(battle.getPlayerDamage()).isGreaterThanOrEqualTo(player.getAttack() + 2);
            assertThat(battle.getMonsterDamage()).isEqualTo(orc.getAttackPower() - player.getDefense() - 2);
        }

        @Test
        @DisplayName("세트 보너스가 공격 데미지와 반격 데미지에 반영된다")
        void test4() {
            Item weapon = ItemFixture.createGoblinSetWeaponWithId();
            Item armor = ItemFixture.createGoblinSetArmorWithId();
            equip(weapon);
            equip(armor);

            Battle battle = attack(orc);

            assertThat(inventory.getActiveSets()).isNotEmpty();
            assertThat(battle.getPlayerDamage()).isGreaterThanOrEqualTo(player.getAttack() + inventory.getAttackBonus());
            assertThat(battle.getMonsterDamage()).isEqualTo(orc.getAttackPower() - player.getDefense() - inventory.getDefenseBonus());
        }
    }

    @Nested
    class NullInventory {

        @Test
        @DisplayName("인벤토리가 null 이어도 보너스 없이 정상 동작한다")
        void test1() {
            Battle battle = new Battle(player, MonsterFixture.unscaled(orc), null, orc.getHp()).attack();

            assertThat(battle.getPlayerDamage()).isGreaterThanOrEqualTo(player.getAttack());
            assertThat(battle.getMonsterDamage()).isEqualTo(orc.getAttackPower() - player.getDefense());
        }
    }

    @Nested
    class Flee {

        @Test
        @DisplayName("데미지가 0이고 플레이어 HP 가 유지된다")
        void test1() {
            Battle battle = flee(slime);

            assertThat(battle.getPlayerDamage()).isEqualTo(0);
            assertThat(battle.isMonsterDefeated()).isFalse();
            assertThat(battle.getPlayerRemainHp()).isEqualTo(player.getHp());
        }
    }

    private Battle attack(Monster monster) {
        return new Battle(player, MonsterFixture.unscaled(monster), inventory, monster.getHp()).attack();
    }

    private Battle attackWithHp(Monster monster, int monsterHp) {
        return new Battle(player, MonsterFixture.unscaled(monster), inventory, monsterHp).attack();
    }

    private Battle flee(Monster monster) {
        return new Battle(player, MonsterFixture.unscaled(monster), inventory, monster.getHp()).flee();
    }

    private void equip(Item item) {
        InventoryItem row = inventory.addItem(item);
        InventoryFixture.assignIds(inventory);
        inventory.equip(row.getId());
    }
}