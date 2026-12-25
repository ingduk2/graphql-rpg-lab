package com.rpg.lab.admin;

import com.rpg.lab.inventory.InventoryItemRepository;
import com.rpg.lab.player.PlayerRepository;
import com.rpg.lab.player.PlayerRole;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminStatsService {

    private final PlayerRepository playerRepository;
    private final InventoryItemRepository inventoryItemRepository;

    public long playerCount() {
        return playerRepository.countByRole(PlayerRole.PLAYER);
    }

    public long totalKills() {
        return playerRepository.sumKillCountByRole(PlayerRole.PLAYER);
    }

    public List<LevelCount> levelDistribution() {
        return playerRepository.countByLevel(PlayerRole.PLAYER);
    }

    public List<ItemOwnership> itemOwnership() {
        return inventoryItemRepository.summarizeOwnership();
    }
}
