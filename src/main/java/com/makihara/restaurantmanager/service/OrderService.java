package com.makihara.restaurantmanager.service;

import com.makihara.restaurantmanager.model.MenuItem;
import com.makihara.restaurantmanager.model.Order;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private final InventoryService inventoryService;

    private final List<Order> orderHistory = new ArrayList<>();

    public OrderService(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    // 注文登録
    public synchronized Order createOrder(int menuId, int quantity) {

        List<MenuItem> items = inventoryService.getAllItems();

        if (menuId < 1 || menuId > items.size()) {
            throw new IllegalArgumentException(
                    "商品番号が正しくありません。"
            );
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "注文数量は1以上にしてください。"
            );
        }

        int index = menuId - 1;

        MenuItem item = items.get(index);

        if (!inventoryService.sellItem(index, quantity)) {
            throw new IllegalStateException(
                    "在庫が不足しています。"
            );
        }

        Order order = new Order(item, quantity);

        orderHistory.add(order);

        return order;
    }

    // 注文履歴の取得
    public synchronized List<Order> getOrderHistory() {
        return List.copyOf(orderHistory);
    }
}