package com.rpg.lab.admin;

import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.TypeRef;
import com.netflix.graphql.dgs.DgsQueryExecutor;
import com.netflix.graphql.types.errors.ErrorType;
import com.rpg.lab.exception.ErrorCode;
import com.rpg.lab.fixture.ItemFixture;
import com.rpg.lab.fixture.PlayerFixture;
import com.rpg.lab.inventory.Inventory;
import com.rpg.lab.inventory.InventoryItem;
import com.rpg.lab.inventory.InventoryRepository;
import com.rpg.lab.item.Item;
import com.rpg.lab.item.ItemRepository;
import com.rpg.lab.player.Player;
import com.rpg.lab.player.PlayerRepository;
import com.rpg.lab.testsupport.IntegrationTest;
import com.rpg.lab.testsupport.TestAuth;
import graphql.ExecutionResult;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@IntegrationTest
@RequiredArgsConstructor
class AdminPlayerDataFetcherTest {

    private final DgsQueryExecutor dgsQueryExecutor;
    private final TestAuth testAuth;
    private final PlayerRepository playerRepository;
    private final InventoryRepository inventoryRepository;
    private final ItemRepository itemRepository;

    private static final String GRANT_GOLD = """
            mutation { grantGold(playerId: "%d", amount: %d) { id gold } }
            """;
    private static final String GRANT_ITEM = """
            mutation { grantItem(playerId: "%d", itemId: "%d", quantity: %d) {
                id inventory { items { id inventoryItemId quantity } }
            } }
            """;

    private Player admin;
    private Player target;

    @BeforeEach
    void setUp() {
        admin = playerRepository.save(PlayerFixture.createAdmin());
        target = playerRepository.save(PlayerFixture.create());
        inventoryRepository.save(Inventory.create(target));
    }

    private String errorCode(ExecutionResult result) {
        assertThat(result.getErrors()).isNotEmpty();
        return (String) result.getErrors().getFirst().getExtensions().get("errorCode");
    }

    private int goldOf(Player player) {
        return playerRepository.findById(player.getId()).orElseThrow().getGold();
    }

    @Nested
    class GrantGold {

        @Test
        @DisplayName("ADMIN 은 다른 플레이어에게 골드를 지급할 수 있다")
        void test1() {
            testAuth.loginAs(admin);
            int before = target.getGold();

            Integer gold = dgsQueryExecutor.executeAndExtractJsonPathAsObject(
                    GRANT_GOLD.formatted(target.getId(), 500),
                    "data.grantGold.gold",
                    Integer.class
            );

            assertThat(gold).isEqualTo(before + 500);
        }

        @Test
        @DisplayName("일반 플레이어는 자기 자신에게도 골드를 지급할 수 없다")
        void test2() {
            testAuth.loginAs(target);
            int before = target.getGold();

            ExecutionResult result = dgsQueryExecutor.execute(GRANT_GOLD.formatted(target.getId(), 500));

            assertThat(errorCode(result)).isEqualTo(ErrorCode.FORBIDDEN.name());
            assertThat(goldOf(target)).isEqualTo(before);
        }

        @Test
        @DisplayName("음수 지급은 INVALID_INPUT 이고 골드는 그대로다")
        void test3() {
            testAuth.loginAs(admin);
            int before = target.getGold();

            ExecutionResult result = dgsQueryExecutor.execute(GRANT_GOLD.formatted(target.getId(), -100));

            assertThat(errorCode(result)).isEqualTo(ErrorCode.INVALID_INPUT.name());
            assertThat(result.getErrors().getFirst().getExtensions())
                    .containsEntry("errorType", ErrorType.BAD_REQUEST.name());
            assertThat(goldOf(target)).isEqualTo(before);
        }

        @Test
        @DisplayName("없는 플레이어면 NOT_FOUND")
        void test4() {
            testAuth.loginAs(admin);

            ExecutionResult result = dgsQueryExecutor.execute(GRANT_GOLD.formatted(999_999L, 100));

            assertThat(errorCode(result)).isEqualTo(ErrorCode.NOT_FOUND.name());
        }
    }

    @Nested
    class GrantItem {

        @Test
        @DisplayName("소모품 3개를 지급하면 한 행에 수량 3으로 들어간다")
        void test1() {
            testAuth.loginAs(admin);
            Item potion = itemRepository.save(ItemFixture.createPotionItem());

            List<Integer> quantities = dgsQueryExecutor.executeAndExtractJsonPathAsObject(
                    GRANT_ITEM.formatted(target.getId(), potion.getId(), 3),
                    "data.grantItem.inventory.items[?(@.id=='%d')].quantity".formatted(potion.getId()),
                    new TypeRef<>() {}
            );

            assertThat(quantities).containsExactly(3);
        }

        @Test
        @DisplayName("장비 2개를 지급하면 서로 다른 행 2개가 생긴다")
        void test2() {
            testAuth.loginAs(admin);
            Item sword = itemRepository.save(ItemFixture.createSwordItem());

            List<String> inventoryItemIds = dgsQueryExecutor.executeAndExtractJsonPathAsObject(
                    GRANT_ITEM.formatted(target.getId(), sword.getId(), 2),
                    "data.grantItem.inventory.items[?(@.id=='%d')].inventoryItemId".formatted(sword.getId()),
                    new TypeRef<>() {}
            );

            assertThat(inventoryItemIds).hasSize(2)
                    .doesNotHaveDuplicates()
                    .doesNotContainNull();
        }

        @Test
        @DisplayName("수량이 99를 넘으면 INVALID_INPUT이고 아무것도 추가되지 않는다")
        void test3() {
            testAuth.loginAs(admin);
            Item potion = itemRepository.save(ItemFixture.createPotionItem());

            ExecutionResult result = dgsQueryExecutor.execute(
                    GRANT_ITEM.formatted(target.getId(), potion.getId(), 100));

            assertThat(errorCode(result)).isEqualTo(ErrorCode.INVALID_INPUT.name());
            Inventory inventory = inventoryRepository.findByPlayerId(target.getId()).orElseThrow();
            assertThat(inventory.getInventoryItems())
                    .extracting(InventoryItem::getItem)
                    .doesNotContain(potion);
        }

        @Test
        @DisplayName("없는 아이템이면 NOT_FOUND")
        void test4() {
            testAuth.loginAs(admin);

            ExecutionResult result = dgsQueryExecutor.execute(
                    GRANT_ITEM.formatted(target.getId(), 999_999L, 1));

            assertThat(errorCode(result)).isEqualTo(ErrorCode.NOT_FOUND.name());
        }

        @Test
        @DisplayName("일반 플레이어는 아이템을 지급할 수 없다")
        void test5() {
            testAuth.loginAs(target);
            Item potion = itemRepository.save(ItemFixture.createPotionItem());

            ExecutionResult result = dgsQueryExecutor.execute(
                    GRANT_ITEM.formatted(target.getId(), potion.getId(), 1));

            assertThat(errorCode(result)).isEqualTo(ErrorCode.FORBIDDEN.name());
        }
    }

    @Nested
    class Detail {

        @Test
        @DisplayName("ADMIN 은 다른 플레이어의 gold 와 inventory 를 조회할 수 있다")
        void test1() {
            target.gainGold(77);
            Item potion = itemRepository.save(ItemFixture.createPotionItem());
            inventoryRepository.findByPlayerId(target.getId()).orElseThrow().addItem(potion, 2);
            inventoryRepository.flush();
            testAuth.loginAs(admin);

            DocumentContext ctx = dgsQueryExecutor.executeAndGetDocumentContext("""
            { player(id: "%d") { gold inventory { items { id quantity } } } }
            """.formatted(target.getId()));

            assertThat(ctx.read("data.player.gold", Integer.class)).isEqualTo(target.getGold());
            List<Integer> quantities = ctx.read(
                    "data.player.inventory.items[?(@.id=='%d')].quantity".formatted(potion.getId()));
            assertThat(quantities).containsExactly(2);
        }
    }
}