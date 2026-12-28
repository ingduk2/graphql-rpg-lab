package com.rpg.lab.shop;

import com.rpg.lab.exception.InvalidInputException;
import com.rpg.lab.item.Item;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Objects;

@Entity
@Table(name = "shop_items")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShopItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id")
    private Item item;

    @Column(nullable = false)
    private int price;

    public static ShopItem create(Item item, int price) {
        ShopItem shopItem = new ShopItem();
        shopItem.item = Objects.requireNonNull(item);
        shopItem.changePrice(price);
        return shopItem;
    }

    public void changePrice(int price) {
        if (price < 1) {
            throw new InvalidInputException("Shop item price must be at least 1: " + price);
        }
        this.price = price;
    }
}
