package com.makihara.restaurantmanager.model;

public class MenuItem {

    // フィールド（商品情報）
    private final String name;
    private final int sellingPrice;
    private final int cost;
    private int stock;
    private final String unit;

    // コンストラクタ
    public MenuItem(String name, int sellingPrice,
                    int cost, int stock, String unit) {

        this.name = name;
        this.sellingPrice = sellingPrice;
        this.cost = cost;
        this.stock = stock;
        this.unit = unit;
    }

    // 商品名の取得
    public String getName() {
        return name;
    }

    // 販売価格の取得
    public int getSellingPrice() {
        return sellingPrice;
    }

    // 原価の取得
    public int getCost() {
        return cost;
    }

    // 在庫数の取得
    public int getStock() {
        return stock;
    }

    // 単位の取得
    public String getUnit() {
        return unit;
    }

    // 粗利益の計算
    public int getGrossProfit() {
        return sellingPrice - cost;
    }

    // 販売処理
    public boolean sell(int quantity) {

        if (quantity <= 0 || quantity > stock) {
            return false;
        }

        stock -= quantity;
        return true;
    }

    // 在庫状況の判定
    public String getStockStatus() {

        if (stock == 0) {
            return "売り切れ";
        }

        if (stock <= 5) {
            return "在庫わずか";
        }

        return "販売可能";
    }
}
