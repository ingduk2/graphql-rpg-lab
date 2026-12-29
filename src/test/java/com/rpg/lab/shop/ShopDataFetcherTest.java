package com.rpg.lab.shop;

import com.jayway.jsonpath.TypeRef;
import com.netflix.graphql.dgs.DgsQueryExecutor;
import com.netflix.graphql.types.errors.ErrorType;
import com.rpg.lab.exception.ErrorCode;
import com.rpg.lab.fixture.ItemFixture;
import com.rpg.lab.fixture.PlayerFixture;
import com.rpg.lab.inventory.Inventory;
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
import org.springframework.http.HttpHeaders;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@IntegrationTest
@RequiredArgsConstructor
class ShopDataFetcherTest {

    private final DgsQueryExecutor dgsQueryExecutor;
    private final ShopItemRepository shopItemRepository;
    private final ItemRepository itemRepository;
    private final PlayerRepository playerRepository;
    private final InventoryRepository inventoryRepository;
    private final TestAuth testAuth;

    private Player player;
    private HttpHeaders headers;

    @BeforeEach
    void setUp() {
        player = playerRepository.save(PlayerFixture.create());
        inventoryRepository.save(Inventory.create(player));
        testAuth.loginAs(player);
        headers = new HttpHeaders();
    }

    @Nested
    class ShopItems {

        @Test
        @DisplayName("상점 아이템 목록을 조회한다")
        void test1() {
            Item item = itemRepository.save(ItemFixture.createSwordItem());
            shopItemRepository.save(ShopItem.create(item, 50));

            List<String> names = dgsQueryExecutor.executeAndExtractJsonPathAsObject(
                    """
                            { shopItems { itemName price } }
                            """,
                    "data.shopItems[*].itemName",
                    new TypeRef<>() {}
            );

            assertThat(names).contains(item.getName());
        }
    }

    @Nested
    class BuyItem {

        @Test
        @DisplayName("골드가 충분하면 구매 성공하고 인벤토리에 아이템이 추가된다")
        void test1() {
            player.gainGold(100);
            playerRepository.save(player);
            Item item = itemRepository.save(ItemFixture.createSwordItem());
            ShopItem shopItem = shopItemRepository.save(ShopItem.create(item, 50));

            List<String> itemIds = dgsQueryExecutor.executeAndExtractJsonPathAsObject(
                    """
                            mutation {
                                buyItem(shopItemId: "%d") { items { id } }
                            }
                            """.formatted(shopItem.getId()),
                    "data.buyItem.items[*].id",
                    Collections.emptyMap(),
                    new TypeRef<>() {},
                    headers
            );

            assertThat(itemIds).contains(String.valueOf(item.getId()));
        }

        @Test
        @DisplayName("골드가 부족하면 GraphQL 에러가 발생한다")
        void test2() {
            Item item = itemRepository.save(ItemFixture.createSwordItem());
            ShopItem shopItem = shopItemRepository.save(ShopItem.create(item, 999));

            ExecutionResult result = dgsQueryExecutor.execute(
                    """
                            mutation {
                                buyItem(shopItemId: "%d") { id }
                            }
                            """.formatted(shopItem.getId()),
                    Collections.emptyMap(),
                    null,
                    headers
            );

            assertThat(result.getErrors()).isNotEmpty();
        }

        @Test
        @DisplayName("이미 보유한 장비도 다시 구매할 수 있고, 인벤토리에 행이 따로 생긴다")
        void test3() {
            player.gainGold(1000);
            playerRepository.save(player);
            Item item = itemRepository.save(ItemFixture.createSwordItem());
            ShopItem shopItem = shopItemRepository.save(ShopItem.create(item, 50));

            String mutation = """
                mutation { buyItem(shopItemId: "%d") { items { id inventoryItemId } } }
            """.formatted(shopItem.getId());
            dgsQueryExecutor.execute(mutation, Collections.emptyMap(), null, headers);

            List<Long> inventoryItemIds = dgsQueryExecutor.executeAndExtractJsonPathAsObject(
                    mutation,
                    "data.buyItem.items[*].inventoryItemId",
                    Collections.emptyMap(),
                    new TypeRef<>() {},
                    headers
            );

            assertThat(inventoryItemIds).hasSize(2).doesNotHaveDuplicates();
        }
    }

    @Nested
    class UpdateShopItemPrice {

        private static final String MUTATION = """
            mutation { updateShopItemPrice(shopItemId: "%d", price: %d) { id price } }
            """;

        private ShopItem shopItem;

        @BeforeEach
        void setUp() {
            Item potion = itemRepository.save(ItemFixture.createPotionItem());
            shopItem =shopItemRepository.save(ShopItem.create(potion, 30));
        }

        @Test
        @DisplayName("ADMIN은 상점 아이템 가격을 변경할 수 있다")
        void test1() {
            testAuth.loginAs(playerRepository.save(PlayerFixture.createAdmin()));

            Integer price = dgsQueryExecutor.executeAndExtractJsonPathAsObject(
                    MUTATION.formatted(shopItem.getId(), 50),
                    "data.updateShopItemPrice.price",
                    Integer.class
            );

            assertThat(price).isEqualTo(50);
        }

        @Test
        @DisplayName("일반 플레이어는 가격을 변경할 수 없다")
        void test2() {
            testAuth.loginAs(playerRepository.save(PlayerFixture.create()));

            ExecutionResult result = dgsQueryExecutor.execute(MUTATION.formatted(shopItem.getId(), 50));

            assertThat(result.getErrors().getFirst().getExtensions())
                    .containsEntry("errorCode", ErrorCode.FORBIDDEN.name());
        }

        @Test
        @DisplayName("가격이 1 미만이면 INVALID_INPUT")
        void test3() {
            testAuth.loginAs(playerRepository.save(PlayerFixture.createAdmin()));

            ExecutionResult result = dgsQueryExecutor.execute(MUTATION.formatted(shopItem.getId(), 0));


            assertThat(result.getErrors().getFirst().getExtensions())
                    .containsEntry("errorCode", ErrorCode.INVALID_INPUT.name())
                    .containsEntry("errorType", ErrorType.BAD_REQUEST.name());
        }

        @Test
        @DisplayName("없는 상점 아이템이면 NOT_FOUND")
        void test4() {
            testAuth.loginAs(playerRepository.save(PlayerFixture.createAdmin()));

            ExecutionResult result = dgsQueryExecutor.execute(MUTATION.formatted(999L, 50));

            assertThat(result.getErrors().getFirst().getExtensions())
                    .containsEntry("errorCode", ErrorCode.NOT_FOUND.name());
        }
    }
}