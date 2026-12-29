package com.makihara.restaurantmanager.config;

import com.makihara.restaurantmanager.model.MenuItem;
import com.makihara.restaurantmanager.service.InventoryService;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;

@Configuration
public class AppConfig {

    @Bean
    public InventoryService inventoryService() {

        ArrayList<MenuItem> menuItems = new ArrayList<>();

        menuItems.add(new MenuItem(
                "焼き鳥", 180, 54, 30, "本"));

        menuItems.add(new MenuItem(
                "唐揚げ", 500, 150, 20, "皿"));

        menuItems.add(new MenuItem(
                "生ビール", 550, 165, 40, "杯"));

        menuItems.add(new MenuItem(
                "枝豆", 350, 70, 25, "皿"));

        menuItems.add(new MenuItem(
                "刺身盛り", 980, 392, 15, "皿"));

        return new InventoryService(menuItems);
    }
}
