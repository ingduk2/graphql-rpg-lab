package com.rpg.lab.admin;

public record ItemOwnership(
        String itemName,
        long ownerCount,
        long totalQuantity
) {
}
