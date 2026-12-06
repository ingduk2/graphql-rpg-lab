package com.rpg.lab.security;

import com.netflix.graphql.dgs.DgsQueryExecutor;
import com.rpg.lab.config.PlayerContextBuilder;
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
import graphql.ExecutionResult;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;

import java.util.Collections;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@IntegrationTest
@RequiredArgsConstructor
public class AuthHoleTest {

    private final DgsQueryExecutor dgsQueryExecutor;
    private final PlayerRepository playerRepository;
    private final InventoryRepository inventoryRepository;
    private final ItemRepository itemRepository;

    private Player victim;
    private Inventory victimInventory;

    @BeforeEach
    void setUp() {
        victim = playerRepository.save(PlayerFixture.create());
        victimInventory =inventoryRepository.save(Inventory.create(victim));
    }

    @Test
    @DisplayName("[구멍] X-Player-Id 헤더만 바꾸면 다른 플레이어의 아이템을 팔 수 있다")
    void headerSpoofing() {
        InventoryItem victimSword = giveSword();
        HttpHeaders spoofed = new HttpHeaders();
        spoofed.add(PlayerContextBuilder.X_PLAYER_ID, String.valueOf(victim.getId()));

        ExecutionResult result = dgsQueryExecutor.execute(
                """
                mutation { sellItem(inventoryItemId: "%d") { id } }
                """.formatted(victimSword.getId()),
                Collections.emptyMap(), null, spoofed);

        // TODO(25-3): 토큰 없이 헤더만으로는 UNAUTHENTICATED 가 나와야 한다
        assertThat(result.getErrors()).isEmpty();
        assertThat(victimInventory.getInventoryItems()).isEmpty();
    }

    @Test
    @DisplayName("[구멍] 인증 없이 player(id)로 다른 플레이어의 골드와 인벤토리를 볼 수 있다")
    void readOthersPrivateFields() {
        giveSword();

        ExecutionResult result = dgsQueryExecutor.execute(
                """
                { player(id: "%d") { name gold inventory { items { name } } } }
                """.formatted(victim.getId()),
                Collections.emptyMap(), null, new HttpHeaders());   // 헤더조차 없음

        // TODO(25-4): 본인/ADMIN 이 아니면 gold, inventory 는 FORBIDDEN 이어야 한다
        assertThat(result.getErrors()).isEmpty();
        Map<String, Object> player = result.<Map<String, Map<String, Object>>>getData().get("player");
        assertThat(player).containsKeys("gold", "inventory");
    }

    private InventoryItem giveSword() {
        Item sword = itemRepository.save(ItemFixture.createSwordItem());
        victimInventory.addItem(sword);
        inventoryRepository.save(victimInventory);
        return inventoryRepository.findWithItemsByPlayerId(victim.getId())
                .orElseThrow()
                .getInventoryItems().getFirst();
    }
}
