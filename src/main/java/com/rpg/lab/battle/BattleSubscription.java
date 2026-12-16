package com.rpg.lab.battle;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsDataFetchingEnvironment;
import com.netflix.graphql.dgs.DgsSubscription;
import com.netflix.graphql.dgs.InputArgument;
import com.rpg.lab.config.WebSocketAuthInterceptor;
import com.rpg.lab.exception.UnauthenticatedException;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;

@DgsComponent
@RequiredArgsConstructor
public class BattleSubscription {

    private final BattleService battleService;

    @DgsSubscription
    public Flux<BattleEvent> battleEvents(
            @InputArgument Long monsterId,
            DgsDataFetchingEnvironment dfe
    ) {
        Long playerId = dfe.getGraphQlContext().get(WebSocketAuthInterceptor.PLAYER_ID);
        if (playerId == null) {
            throw new UnauthenticatedException("Authentication required");
        }
        return battleService.streamBattle(playerId, monsterId);
    }
}
