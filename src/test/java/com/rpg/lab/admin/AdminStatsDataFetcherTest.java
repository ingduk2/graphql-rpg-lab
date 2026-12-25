package com.rpg.lab.admin;

import com.netflix.graphql.dgs.DgsQueryExecutor;
import com.netflix.graphql.types.errors.ErrorType;
import com.rpg.lab.exception.ErrorCode;
import com.rpg.lab.fixture.PlayerFixture;
import com.rpg.lab.player.Player;
import com.rpg.lab.player.PlayerRepository;
import com.rpg.lab.testsupport.IntegrationTest;
import com.rpg.lab.testsupport.QueryCounter;
import com.rpg.lab.testsupport.TestAuth;
import graphql.ExecutionResult;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@IntegrationTest
@RequiredArgsConstructor
class AdminStatsDataFetcherTest {

    private final DgsQueryExecutor dgsQueryExecutor;
    private final PlayerRepository playerRepository;
    private final TestAuth testAuth;
    private final QueryCounter queryCounter;

    @Test
    @DisplayName("ADMIN은 플레이어 수와 레벨 분포를 조회할 수 있고, ADMIN 계정은 제외된다")
    void test1() {
        playerRepository.save(PlayerFixture.create());
        Player leveled = playerRepository.save(PlayerFixture.create());
        leveled.gainExp(1000);
        playerRepository.save(leveled);
        testAuth.loginAs(playerRepository.save(PlayerFixture.createAdmin()));

        ExecutionResult result = dgsQueryExecutor.execute(
                "{ adminStats { playerCount levelDistribution { level playerCount }}}"
        );

        assertThat(result.getErrors()).isEmpty();
        Map<String, Object> stats = result.<Map<String, Map<String, Object>>>getData().get("adminStats");
        assertThat(stats.get("playerCount")).isEqualTo(2);
        assertThat((List<?>) stats.get("levelDistribution")).hasSize(2);
    }

    @Test
    @DisplayName("일반 플레이어가 조회하면 FORBIDDEN")
    void test2() {
        testAuth.loginAs(playerRepository.save(PlayerFixture.create()));

        ExecutionResult result = dgsQueryExecutor.execute("{ adminStats { playerCount } }");

        assertThat(result.getErrors().getFirst().getExtensions())
                .containsEntry("errorCode", ErrorCode.FORBIDDEN.name())
                .containsEntry("errorType", ErrorType.PERMISSION_DENIED.name());
    }

    @Test
    @DisplayName("요청한 지표만 계산한다 (playerCount만 요청하면 쿼리 1개)")
    void test3() {
        testAuth.loginAs(playerRepository.save(PlayerFixture.createAdmin()));

        long onlyCount = queryCounter.count(() ->
                dgsQueryExecutor.execute("{ adminStats { playerCount } }"));

        long allStats = queryCounter.count(() ->
                dgsQueryExecutor.execute("""
                        { adminStats { playerCount totalKills
                          levelDistribution { level } itemOwnership { itemName } } }
                        """));

        assertThat(onlyCount).isEqualTo(1);
        assertThat(allStats).isEqualTo(4);
    }
}