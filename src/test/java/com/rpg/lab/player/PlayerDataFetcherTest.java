package com.rpg.lab.player;

import com.jayway.jsonpath.TypeRef;
import com.netflix.graphql.dgs.DgsQueryExecutor;
import com.netflix.graphql.types.errors.ErrorType;
import com.rpg.lab.exception.ErrorCode;
import com.rpg.lab.fixture.PlayerFixture;
import com.rpg.lab.inventory.Inventory;
import com.rpg.lab.inventory.InventoryRepository;
import com.rpg.lab.testsupport.IntegrationTest;
import com.rpg.lab.testsupport.TestAuth;
import graphql.ExecutionResult;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@IntegrationTest
@RequiredArgsConstructor
class PlayerDataFetcherTest {

    private final DgsQueryExecutor dgsQueryExecutor;
    private final PlayerRepository playerRepository;
    private final InventoryRepository inventoryRepository;
    private final TestAuth testAuth;

    @Nested
    class Players {

        @Test
        @DisplayName("ADMIN은 전체 플레이어 목록을 조회할 수 있다")
        void test1() {
            Player player = playerRepository.save(PlayerFixture.create());
            Player admin = playerRepository.save(PlayerFixture.createAdmin());
            testAuth.loginAs(admin);

            List<String> results = dgsQueryExecutor.executeAndExtractJsonPathAsObject(
                    "{ players { id name } }",
                    "data.players[*].name",
                    new TypeRef<>() {}
            );

            assertThat(results).containsExactlyInAnyOrder(player.getName(), admin.getName());
        }

        @Test
        @DisplayName("일반 플레이어가 전체 목록을 조회하면 FORBIDDEN")
        void test2() {
            testAuth.loginAs(playerRepository.save(PlayerFixture.create()));

            ExecutionResult result = dgsQueryExecutor.execute("{ players { id name } }");

            assertThat(result.getErrors().getFirst().getExtensions())
                    .containsEntry("errorCode", ErrorCode.FORBIDDEN.name())
                    .containsEntry("errorType", ErrorType.PERMISSION_DENIED.name());
        }

        @Test
        @DisplayName("로그인 없이 전체 목록을 조회하면 UNAUTHENTICATED")
        void test3() {
            ExecutionResult result = dgsQueryExecutor.execute("{ players { id name } }");

            assertThat(result.getErrors().getFirst().getExtensions())
                    .containsEntry("errorCode", ErrorCode.UNAUTHENTICATED.name());
        }
    }

    @Nested
    class GetPlayer {

        @Test
        @DisplayName("id 로 특정 플레이어를 조회하면 이름/레벨/스탯이 담겨있다")
        void test1() {
            Player player = playerRepository.save(PlayerFixture.create());

            String result = dgsQueryExecutor.executeAndExtractJsonPathAsObject(
                            """
                            { player(id: "%d") { name level stats { attack defense speed } } }
                            """.formatted(player.getId()),
                    "data.player.name",
                    String.class
            );

            assertThat(result).isEqualTo(player.getName());
        }

        @Test
        @DisplayName("존재하지 않는 id 로 조회하면 GraphQL 에러가 발생한다")
        void test2() {
            ExecutionResult result = dgsQueryExecutor.execute(
                            """
                            { player(id: "999") { name }}
                            """
            );

            assertThat(result.getErrors()).isNotEmpty();
        }

        @Test
        @DisplayName("플레이어 조회 시 gold 가 응답에 담긴다")
        void test3() {
            Player player = playerRepository.save(PlayerFixture.create());
            testAuth.loginAs(player);

            Integer gold = dgsQueryExecutor.executeAndExtractJsonPathAsObject(
                    """
                            { player(id: %d) { gold } }
                            """.formatted(player.getId()),
                    "data.player.gold",
                    Integer.class
            );

            assertThat(gold).isEqualTo(0);
        }

        @Test
        @DisplayName("본인은 자신의 gold 와 inventory 를 볼 수 있다")
        void test4() {
            Player me = playerRepository.save(PlayerFixture.create());
            inventoryRepository.save(Inventory.create(me));
            testAuth.loginAs(me);

            ExecutionResult result = dgsQueryExecutor.execute(
                    "{ player(id: \"%d\") { gold inventory { items { name } } } }".formatted(me.getId())
            );

            assertThat(result.getErrors()).isEmpty();
        }

        @Test
        @DisplayName("ADMIN 은 다른 플레이어의 gold 와 inventory 를 볼 수 있다")
        void test5() {
            Player other = playerRepository.save(PlayerFixture.create());
            inventoryRepository.save(Inventory.create(other));
            Player admin =playerRepository.save(PlayerFixture.createAdmin());
            testAuth.loginAs(admin);

            ExecutionResult result = dgsQueryExecutor.execute(
                    "{ player(id: \"%d\") { gold inventory { items { name } } } }".formatted(other.getId())
            );

            assertThat(result.getErrors()).isEmpty();
        }
    }

    @Nested
    class CreatePlayer {

        @Test
        @DisplayName("플레이어를 생성하면 초기 레벨/hp/exp 가 응답에 담긴다")
        void test1() {
            Integer level = dgsQueryExecutor.executeAndExtractJsonPathAsObject(
                    """
                            mutation {
                                createPlayer(input: { name: "테스트유저", password: "password"}) { level exp }
                            }
                            """,
                    "data.createPlayer.level",
                    Integer.class
            );

            assertThat(level).isEqualTo(1);
        }

        @Test
        @DisplayName("생성 시 Inventory 도 함께 만들어진다")
        void test2() {
            String id = dgsQueryExecutor.executeAndExtractJsonPathAsObject(
                    """
                            mutation {
                                createPlayer(input: { name: "테스트유저", password: "password"}) { id }
                            }
                            """,
                    "data.createPlayer.id",
                    String.class
            );

            assertThat(inventoryRepository.findByPlayerId(Long.parseLong(id))).isPresent();
        }

        @Test
        @DisplayName("이미 있는 이름으로 생성하면 DUPLICATE_PLAYER_NAME 에러 코드가 내려온다")
        void test3() {
            String mutation = """
                mutation { createPlayer(input: { name: "중복이름", password: "password" }) { id } }
            """;
            dgsQueryExecutor.execute(mutation);

            ExecutionResult result = dgsQueryExecutor.execute(mutation);

            assertThat(result.getErrors().getFirst().getExtensions())
                    .containsEntry("errorCode", ErrorCode.DUPLICATE_PLAYER_NAME.name())
                    .containsEntry("userMessage", ErrorCode.DUPLICATE_PLAYER_NAME.getUserMessage());
        }
    }

    @Nested
    class Leaderboard {

        @Test
        @DisplayName("리더보드를 조회하면 레벨 순으로 정렬된 결과가 온다")
        void test1() {
            Player low = playerRepository.save(PlayerFixture.create());
            Player high = playerRepository.save(PlayerFixture.create());
            high.gainExp(1000);
            playerRepository.save(high);

            List<String> results = dgsQueryExecutor.executeAndExtractJsonPathAsObject(
                    """
                    { leaderboard(limit: 10) { rank playerName level } }
                    """,
                    "data.leaderboard[*].playerName",
                    new TypeRef<>() {}
            );

            assertThat(results).containsExactly(high.getName(), low.getName());
        }

        @Test
        @DisplayName("limit 을 생략하면 기본값으로 조회된다")
        void test2() {
            for (int i = 0; i < 15; i++) {
                playerRepository.save(PlayerFixture.create());
            }

            List<Integer> results = dgsQueryExecutor.executeAndExtractJsonPathAsObject(
                    """
                    { leaderboard { rank } }
                    """,
                    "data.leaderboard[*].rank",
                    new TypeRef<>() {}
            );

            assertThat(results).hasSize(10);
        }
    }
}