package com.makihara.restaurantmanager.controller;

import com.makihara.restaurantmanager.model.MenuItem;
import com.makihara.restaurantmanager.service.InventoryService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    // コンストラクタによる依存性注入
    public InventoryController(
            InventoryService inventoryService) {

        this.inventoryService = inventoryService;
    }

    // 在庫一覧の取得
    @GetMapping
    public List<InventoryResponse> getInventory() {

        return inventoryService.getAllItems()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // 在庫アラートの取得
    @GetMapping("/alerts")
    public List<InventoryResponse> getInventoryAlerts() {

        return inventoryService.getAllItems()
                .stream()
                .filter(item -> item.getStock() <= 5)
                .map(this::toResponse)
                .toList();
    }

    // 商品情報をDTOに変換
    private InventoryResponse toResponse(MenuItem item) {

        return new InventoryResponse(
                item.getName(),
                item.getStock(),
                item.getUnit(),
                item.getStockStatus()
        );
    }

    // 在庫情報のDTO
    public record InventoryResponse(
            String name,
            int stock,
            String unit,
            String status
    ) {
    }
}