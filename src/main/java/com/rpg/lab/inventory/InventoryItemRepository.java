package com.rpg.lab.inventory;

import com.rpg.lab.admin.ItemOwnership;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import java.util.List;

public interface InventoryItemRepository extends Repository<InventoryItem, Long> {

    @Query("""
            SELECT new com.rpg.lab.admin.ItemOwnership(
                ii.item.name, COUNT(DISTINCT ii.inventory.id), SUM(ii.quantity))
            FROM InventoryItem ii
            GROUP BY ii.item.id, ii.item.name
            ORDER BY SUM(ii.quantity) DESC
            """)
    List<ItemOwnership> summarizeOwnership();
}
