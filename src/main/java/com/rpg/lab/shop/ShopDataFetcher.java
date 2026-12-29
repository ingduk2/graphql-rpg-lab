package com.rpg.lab.shop;

import com.netflix.graphql.dgs.*;
import com.netflix.graphql.dgs.context.DgsContext;
import com.rpg.lab.config.PlayerContext;
import com.rpg.lab.inventory.InventoryResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@DgsComponent
@RequiredArgsConstructor
public class ShopDataFetcher {

    private final ShopService shopService;

    @DgsQuery
    public List<ShopItemResponse> shopItems() {
        return shopService.getShopItems();
    }

    @DgsMutation
    public InventoryResponse buyItem(
            @InputArgument Long shopItemId,
            DgsDataFetchingEnvironment dfe
    ) {
        PlayerContext context = DgsContext.getCustomContext(dfe);
        return shopService.buyItem(context.requirePlayerId(), shopItemId);
    }

    @DgsMutation
    @PreAuthorize("hasRole('ADMIN')")
    public ShopItemResponse updateShopItemPrice(
            @InputArgument Long shopItemId,
            @InputArgument Integer price
    ) {
        return shopService.updateShopItemPrice(shopItemId, price);
    }
}
