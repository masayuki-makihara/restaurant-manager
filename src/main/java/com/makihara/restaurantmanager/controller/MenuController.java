package com.makihara.restaurantmanager.controller;

import com.makihara.restaurantmanager.service.InventoryService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class MenuController {

    private final InventoryService inventoryService;

    // コンストラクタによる依存性注入
    public MenuController(
            InventoryService inventoryService) {

        this.inventoryService = inventoryService;
    }

    // トップページ
    @GetMapping("/")
    public String home() {

        return "Restaurant Managerへようこそ！";
    }

    // 商品一覧取得API
    @GetMapping("/api/menu")
    public List<MenuResponse> getMenu() {

        return inventoryService.getAllItems()
                .stream()
                .map(item -> new MenuResponse(
                        item.getName(),
                        item.getSellingPrice(),
                        item.getStock(),
                        item.getUnit()
                ))
                .toList();
    }

    // APIで返す商品情報
    public record MenuResponse(
            String name,
            int sellingPrice,
            int stock,
            String unit
    ) {
    }
}