package com.rpg.lab.security;

import com.netflix.graphql.dgs.DgsQueryExecutor;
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
    private final TestAuth testAuth;

    private Player victim;
    private Inventory victimInventory;

    @BeforeEach
    void setUp() {
        victim = playerRepository.save(PlayerFixture.create());
        victimInventory =inventoryRepository.save(Inventory.create(victim));
    }

    @Test
    @DisplayName("[막힘] 토큰 없이 X-Player-Id 헤더만 보내면 UNAUTHENTICATED")
    void headerSpoofing() {
        InventoryItem victimSword = giveSword();
        HttpHeaders spoofed = new HttpHeaders();
        spoofed.add("X-Player-Id", String.valueOf(victim.getId()));   // 예전 방식 그대로 시도

        ExecutionResult result = dgsQueryExecutor.execute(
                """
                mutation { sellItem(inventoryItemId: "%d") { id } }
                """.formatted(victimSword.getId()),
                Collections.emptyMap(), null, spoofed);

        assertThat(result.getErrors().getFirst().getExtensions())
                .containsEntry("errorCode", ErrorCode.UNAUTHENTICATED.name())
                .containsEntry("errorType", ErrorCode.UNAUTHENTICATED.getErrorType().name());
        assertThat(victimInventory.getInventoryItems()).hasSize(1);
    }

    @Test
    @DisplayName("[막힘] 내 토큰으로 다른 플레이어의 아이템 행을 팔 수 없다")
    void sellOthersItemWithOwnToken() {
        InventoryItem victimSword = giveSword();
        Player attacker = playerRepository.save(PlayerFixture.create());
        inventoryRepository.save(Inventory.create(attacker));
        testAuth.loginAs(attacker);

        ExecutionResult result = dgsQueryExecutor.execute(
                """
                mutation { sellItem(inventoryItemId: "%d") { id } }
                """.formatted(victimSword.getId()),
                Collections.emptyMap(), null, new HttpHeaders());

        assertThat(result.getErrors().getFirst().getExtensions())
                .containsEntry("errorCode", ErrorCode.NOT_FOUND.name())
                .containsEntry("errorType", ErrorCode.NOT_FOUND.getErrorType().name());
        assertThat(victimInventory.getInventoryItems()).hasSize(1);
    }

    @Test
    @DisplayName("[막힘] 다른 플레이어를 조회하면 gold, inventory는 FORBIDDEN이고 이름은 보인다")
    void readOthersPrivateFields() {
        giveSword();
        Player other = playerRepository.save(PlayerFixture.create());
        testAuth.loginAs(other);

        ExecutionResult result = dgsQueryExecutor.execute(
                """
                { player(id: "%d") { name gold inventory { items { name } } } }
                """.formatted(victim.getId()),
                Collections.emptyMap(), null, new HttpHeaders());   // 헤더조차 없음

        Map<String, Object> player = result.<Map<String, Map<String, Object>>>getData().get("player");
        assertThat(player.get("name")).isEqualTo(victim.getName());
        assertThat(player.get("gold")).isNull();
        assertThat(player.get("inventory")).isNull();
        assertThat(result.getErrors())
                .hasSize(2)
                .allSatisfy(e -> assertThat(e.getExtensions()).containsEntry("errorCode", ErrorCode.FORBIDDEN.name()));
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
