package com.makihara.restaurantmanager.model;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Order {

    // 注文情報
    private final String itemName;
    private final int quantity;
    private final int sellingPrice;
    private final int cost;
    private final String unit;
    private final LocalDateTime orderTime;

    // コンストラクタ
    public Order(MenuItem item, int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "注文数量は1以上にしてください。"
            );
        }

        this.itemName = item.getName();
        this.quantity = quantity;
        this.sellingPrice = item.getSellingPrice();
        this.cost = item.getCost();
        this.unit = item.getUnit();
        this.orderTime = LocalDateTime.now();
    }

    // 商品名の取得
    public String getItemName() {
        return itemName;
    }

    // 注文数量の取得
    public int getQuantity() {
        return quantity;
    }

    // 販売価格の取得
    public int getSellingPrice() {
        return sellingPrice;
    }

    // 原価の取得
    public int getCost() {
        return cost;
    }

    // 単位の取得
    public String getUnit() {
        return unit;
    }

    // 注文金額の計算
    public int getTotalPrice() {
        return sellingPrice * quantity;
    }

    // 注文ごとの粗利益計算
    public int getTotalProfit() {
        return (sellingPrice - cost) * quantity;
    }

    // 注文日時の取得
    public LocalDateTime getOrderTime() {
        return orderTime;
    }

    // 注文日時の表示形式
    public String getFormattedTime() {

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");

        return orderTime.format(formatter);
    }
}