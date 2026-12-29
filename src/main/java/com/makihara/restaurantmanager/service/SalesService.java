package com.makihara.restaurantmanager.service;

import com.makihara.restaurantmanager.model.Order;
import java.util.List;

public class SalesService {

    private final List<Order> orderHistory;

    // コンストラクタ
    public SalesService(List<Order> orderHistory) {
        this.orderHistory = orderHistory;
    }

    // 売上合計
    public int calculateTotalSales() {

        int total = 0;

        for (Order order : orderHistory) {
            total += order.getTotalPrice();
        }

        return total;
    }

    // 原価合計
    public int calculateTotalCost() {

        int total = 0;

        for (Order order : orderHistory) {
            total += order.getCost() * order.getQuantity();
        }

        return total;
    }

    // 粗利益合計
    public int calculateTotalGrossProfit() {

        int total = 0;

        for (Order order : orderHistory) {
            total += order.getTotalProfit();
        }

        return total;
    }

    // 原価率
    public double calculateCostRate() {

        int totalSales = calculateTotalSales();

        if (totalSales == 0) {
            return 0.0;
        }

        return (double) calculateTotalCost()
                / totalSales * 100;
    }

    // 粗利益率
    public double calculateGrossProfitMargin() {

        int totalSales = calculateTotalSales();

        if (totalSales == 0) {
            return 0.0;
        }

        return (double) calculateTotalGrossProfit()
                / totalSales * 100;
    }

    // 注文件数
    public int getOrderCount() {
        return orderHistory.size();
    }

    // 商品別販売数量
    public int calculateSalesQuantity(String itemName) {

        int total = 0;

        for (Order order : orderHistory) {

            if (order.getItemName().equals(itemName)) {
                total += order.getQuantity();
            }
        }

        return total;
    }
}