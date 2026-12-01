package com.rpg.lab.achievement;

import com.jayway.jsonpath.TypeRef;
import com.netflix.graphql.dgs.DgsQueryExecutor;
import com.rpg.lab.config.PlayerContextBuilder;
import com.rpg.lab.fixture.PlayerFixture;
import com.rpg.lab.player.Player;
import com.rpg.lab.player.PlayerRepository;
import com.rpg.lab.testsupport.IntegrationTest;
import com.rpg.lab.testsupport.QueryCounter;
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
class AchievementDataFetcherTest {

    private final DgsQueryExecutor dgsQueryExecutor;
    private final AchievementRepository achievementRepository;
    private final PlayerRepository playerRepository;
    private final QueryCounter queryCounter;

    private Player player;
    private HttpHeaders headers;

    @BeforeEach
    void setUp() {
        player = playerRepository.save(PlayerFixture.create());
        headers = new HttpHeaders();
        headers.add(PlayerContextBuilder.X_PLAYER_ID, String.valueOf(player.getId()));
    }

    @Nested
    class MyAchievements {

        @Test
        @DisplayName("업적 목록과 조건이 응답에 담긴다")
        void test1() {
            achievementRepository.save(
                    Achievement.create("첫 걸음", "레벨 1 달성", AchievementType.LEVEL, 1)
            );

            List<Integer> targetCounts = dgsQueryExecutor.executeAndExtractJsonPathAsObject(
                    """
                            { myAchievements { title conditions { targetCount } } }
                            """,
                    "data.myAchievements[?(@.title=='첫 걸음')].conditions[*].targetCount",
                    Collections.emptyMap(),
                    new TypeRef<>() {},
                    headers
            );

            assertThat(targetCounts).containsExactly(1);
        }
    }

    @Nested
    class QueryCount {
        @Test
        @DisplayName("업적 조건 조회 쿼리 수는 업적 개수와 무관하다 (DataLoader 배치)")
        void test1() {
            String query = "{ myAchievements { title conditions { type targetCount currentCount } } }";

            saveUnreachableAchievements(1);
            long withOne = queryCounter.count(() ->
                    dgsQueryExecutor.execute(query, Collections.emptyMap(), null, headers));

            saveUnreachableAchievements(19);
            long withTwenty = queryCounter.count(() ->
                    dgsQueryExecutor.execute(query, Collections.emptyMap(), null, headers));

            assertThat(withTwenty).isEqualTo(withOne);
        }

        private void saveUnreachableAchievements(int count) {
            for (int i = 0; i < count; i++) {
                Achievement achievement = Achievement.create("업적" + i, "도달 불가", AchievementType.KILL_COUNT, 10_000)
                        .addCondition(AchievementType.LEVEL, 999);

                achievementRepository.save(achievement);
            }
        }
    }
}