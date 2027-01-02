package com.rpg.lab.admin;

import com.rpg.lab.exception.EntityNotFoundException;
import com.rpg.lab.inventory.Inventory;
import com.rpg.lab.inventory.InventoryRepository;
import com.rpg.lab.item.Item;
import com.rpg.lab.item.ItemRepository;
import com.rpg.lab.player.Player;
import com.rpg.lab.player.PlayerReader;
import com.rpg.lab.player.PlayerResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminPlayerService {

    private final PlayerReader playerReader;
    private final InventoryRepository inventoryRepository;
    private final ItemRepository itemRepository;

    @Transactional
    public PlayerResponse grantGold(Long playerId, int amount) {
        Player player = playerReader.getById(playerId);
        player.gainGold(amount);
        return PlayerResponse.from(player);
    }

    @Transactional
    public PlayerResponse grantItem(Long playerId, Long itemId, int quantity) {
        Player player = playerReader.getById(playerId);
        Inventory inventory = inventoryRepository.findByPlayerId(playerId)
                .orElseThrow(() -> new EntityNotFoundException("Inventory not found for player: " + player));
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new EntityNotFoundException("Item not found: " + itemId));

        inventory.addItem(item, quantity);
        inventoryRepository.flush();
        return PlayerResponse.from(player);
    }
}
