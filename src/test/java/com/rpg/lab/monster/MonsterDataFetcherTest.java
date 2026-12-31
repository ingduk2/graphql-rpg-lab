package com.rpg.lab.monster;

import com.jayway.jsonpath.TypeRef;
import com.netflix.graphql.dgs.DgsQueryExecutor;
import com.netflix.graphql.types.errors.ErrorType;
import com.rpg.lab.exception.ErrorCode;
import com.rpg.lab.fixture.ItemFixture;
import com.rpg.lab.fixture.MonsterFixture;
import com.rpg.lab.fixture.PlayerFixture;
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
class MonsterDataFetcherTest {

    private final DgsQueryExecutor dgsQueryExecutor;
    private final MonsterRepository monsterRepository;
    private final PlayerRepository playerRepository;
    private final ItemRepository itemRepository;
    private final MonsterDropRepository monsterDropRepository;
    private final TestAuth testAuth;

    private Player player;
    private HttpHeaders headers;

    @BeforeEach
    void setUp() {
        player = playerRepository.save(PlayerFixture.create());
        testAuth.loginAs(player);
        headers = new HttpHeaders();
    }

    @Nested
    class Monsters {

        @Test
        @DisplayName("전체 몬스터 목록을 조회한다")
        void test1() {
            monsterRepository.save(MonsterFixture.createSlime());

            List<String> results = dgsQueryExecutor.executeAndExtractJsonPathAsObject(
                    """
                            { monsters { name }}
                            """,
                    "data.monsters[*].name",
                    new TypeRef<>() {}
            );

            assertThat(results).hasSize(1);
        }

        @Test
        @DisplayName("몬스터가 없으면 빈 리스트를 반환한다")
        void test2() {
            List<String> results = dgsQueryExecutor.executeAndExtractJsonPathAsObject(
                    """
                            { monsters { name }}
                            """,
                    "data.monsters[*].name",
                    new TypeRef<>() {}
            );

            assertThat(results).isEmpty();
        }
    }

    @Nested
    class GetMonster {

        @Test
        @DisplayName("id 로 특정 몬스터를 조회하면 스탯이 담겨있다")
        void test1() {
            Monster monster = monsterRepository.save(MonsterFixture.createOrc());

            String result = dgsQueryExecutor.executeAndExtractJsonPathAsObject(
                    """
                            { monster(id: "%d") { name hp attackPower } }
                            """.formatted(monster.getId()),
                    "data.monster.name",
                    Collections.emptyMap(),
                    String.class,
                    headers
            );

            assertThat(result).isEqualTo(monster.getName());
        }

        @Test
        @DisplayName("존재하지 않는 id 로 조회하면 GraphQL 에러가 발생한다")
        void test2() {
            ExecutionResult result = dgsQueryExecutor.execute(
                    """
                            { monster(id: "999") { name } }
                            """
            );

            assertThat(result.getErrors()).isNotEmpty();
        }
    }

    @Nested
    class AdminMutation {

        private static final String CREATE = """
                mutation { createMonster(input: { name: "트롤", hp: %d, attackPower: 30, expReward: 150 }) { id name hp maxHp } }
                """;

        private Player admin;

        @BeforeEach
        void setUp() {
            admin = playerRepository.save(PlayerFixture.createAdmin());
        }

        @Test
        @DisplayName("ADMIN은 몬스터를 생성할 수 있다")
        void test1() {
            testAuth.loginAs(admin);

            String name = dgsQueryExecutor.executeAndExtractJsonPathAsObject(
                    CREATE.formatted(200),
                    "data.createMonster.name",
                    String.class
            );

            assertThat(name).isEqualTo("트롤");
        }

        @Test
        @DisplayName("일반 플레이어는 몬스터를 생성할 수 없다")
        void test2() {
            testAuth.loginAs(player);

            ExecutionResult result = dgsQueryExecutor.execute(CREATE.formatted(200));

            assertThat(result.getErrors().getFirst().getExtensions())
                    .containsEntry("errorCode", ErrorCode.FORBIDDEN.name());
        }

        @Test
        @DisplayName("hp가 1 미만이면 INVALID_INPUT")
        void test3() {
            testAuth.loginAs(admin);

            ExecutionResult result = dgsQueryExecutor.execute(CREATE.formatted(0));

            assertThat(result.getErrors().getFirst().getExtensions())
                    .containsEntry("errorCode", ErrorCode.INVALID_INPUT.name())
                    .containsEntry("errorType", ErrorType.BAD_REQUEST.name());
        }

        @Test
        @DisplayName("ADMIN 은 몬스터를 수정할 수 있다")
        void test4() {
            Monster slime = monsterRepository.save(MonsterFixture.createSlime());
            testAuth.loginAs(admin);

            Integer hp = dgsQueryExecutor.executeAndExtractJsonPathAsObject(
                    """
                    mutation { updateMonster(id: "%d", input: { name: "킹슬라임", hp: 300, attackPower: 10, expReward: 50 }) { hp } }
                    """.formatted(slime.getId()),
                    "data.updateMonster.hp",
                    Integer.class
            );

            assertThat(hp).isEqualTo(300);
        }

        @Test
        @DisplayName("없는 몬스터를 수정하면 NOT_FOUND")
        void test5() {
            testAuth.loginAs(admin);

            ExecutionResult result = dgsQueryExecutor.execute(
                """
                mutation { updateMonster(id: "999", input: { name: "x", hp: 1, attackPower: 0, expReward: 0 }) { id } }
                """
            );

            assertThat(result.getErrors().getFirst().getExtensions())
                    .containsEntry("errorCode", ErrorCode.NOT_FOUND.name());
        }
    }

    @Nested
    class DropRate {

        private static final String UPDATE = """
            mutation { updateDropRate(monsterDropId: "%d", dropRate: %s) { id dropRate } }
            """;

        private MonsterDrop drop;

        @BeforeEach
        void setUp() {
            Monster slime = monsterRepository.save(MonsterFixture.createSlime());
            Item sword = itemRepository.save(ItemFixture.createSwordItem());
            drop = monsterDropRepository.save(MonsterDrop.create(slime, sword, 0.5));
        }

        @Test
        @DisplayName("ADMIN 은 드랍 목록을 몬스터/아이템 이름과 함꼐 조회할 수 있다")
        void test1() {
            Player admin = playerRepository.save(PlayerFixture.createAdmin());
            testAuth.loginAs(admin);

            List<String> itemNames = dgsQueryExecutor.executeAndExtractJsonPathAsObject(
                    "{ monsterDrops { id monsterName itemName dropRate } }",
                    "data.monsterDrops[?(@.id=='%d')].itemName".formatted(drop.getId()),
                    new TypeRef<>() {}
            );

            assertThat(itemNames).containsExactly(drop.getItem().getName());
        }

        @Test
        @DisplayName("ADMIN은 드랍률을 변경할 수 있다")
        void test2() {
            Player admin = playerRepository.save(PlayerFixture.createAdmin());
            testAuth.loginAs(admin);

            Double dropRate = dgsQueryExecutor.executeAndExtractJsonPathAsObject(
                    UPDATE.formatted(drop.getId(), "0.2"),
                    "data.updateDropRate.dropRate",
                    Double.class
            );

            assertThat(dropRate).isEqualTo(0.2);
        }

        @Test
        @DisplayName("일반 플레이어는 드랍률을 변경할 수 없다")
        void test3() {
            Player player = playerRepository.save(PlayerFixture.create());
            testAuth.loginAs(player);

            ExecutionResult result = dgsQueryExecutor.execute(UPDATE.formatted(drop.getId(), "0.2"));

            assertThat(result.getErrors().getFirst().getExtensions())
                    .containsEntry("errorCode", ErrorCode.FORBIDDEN.name());
        }

        @Test
        @DisplayName("드랍률이 1.0 . 넘으면 INVALID_INPUT")
        void test4() {
            Player admin = playerRepository.save(PlayerFixture.createAdmin());
            testAuth.loginAs(admin);

            ExecutionResult result = dgsQueryExecutor.execute(UPDATE.formatted(drop.getId(), "1.5"));

            assertThat(result.getErrors().getFirst().getExtensions())
                    .containsEntry("errorCode", ErrorCode.INVALID_INPUT.name())
                    .containsEntry("errorType", ErrorType.BAD_REQUEST.name());
        }

        @Test
        @DisplayName("없는 드랍이면 NOT_FOUND")
        void test5() {
            Player admin = playerRepository.save(PlayerFixture.createAdmin());
            testAuth.loginAs(admin);

            ExecutionResult result = dgsQueryExecutor.execute(UPDATE.formatted(999L, "0.2"));

            assertThat(result.getErrors().getFirst().getExtensions())
                    .containsEntry("errorCode", ErrorCode.NOT_FOUND.name());
        }
    }
}