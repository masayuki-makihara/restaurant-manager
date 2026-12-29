package com.makihara.restaurantmanager.service;

import com.makihara.restaurantmanager.model.MenuItem;
import java.util.List;

public class InventoryService {

    private final List<MenuItem> menuItems;

    // コンストラクタ
    public InventoryService(List<MenuItem> menuItems) {
        this.menuItems = menuItems;
    }

    // 在庫の減算
    public boolean sellItem(int index, int quantity) {

        if (index < 0 || index >= menuItems.size()) {
            return false;
        }

        MenuItem item = menuItems.get(index);

        return item.sell(quantity);
    }

    // 在庫情報の取得
    public List<MenuItem> getAllItems() {
        return List.copyOf(menuItems);
    }

    // 在庫が少ない商品の取得
    public List<MenuItem> getLowStockItems() {

        return menuItems.stream()
                .filter(item -> item.getStock() > 0)
                .filter(item -> item.getStock() <= 5)
                .toList();
    }

    // 売り切れ商品の取得
    public List<MenuItem> getSoldOutItems() {

        return menuItems.stream()
                .filter(item -> item.getStock() == 0)
                .toList();
    }
}