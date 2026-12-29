package com.makihara.restaurantmanager.console;

import com.makihara.restaurantmanager.model.MenuItem;
import com.makihara.restaurantmanager.model.Order;
import com.makihara.restaurantmanager.service.InventoryService;
import com.makihara.restaurantmanager.service.SalesService;
import com.makihara.restaurantmanager.util.CsvExporter;
import java.util.Scanner;
import java.util.ArrayList;
import java.io.IOException;
import java.nio.file.Path;

public class Main {

    // 商品一覧
    static final ArrayList<MenuItem> menuItems = new ArrayList<>();

    // 注文履歴
    static final ArrayList<Order> orderHistory = new ArrayList<>();

    // 売上管理サービス
    static final SalesService salesService =
            new SalesService(orderHistory);

    // 在庫管理サービス
    static final InventoryService inventoryService =
            new InventoryService(menuItems);

    // CSV出力サービス
    static final CsvExporter csvExporter =
            new CsvExporter(menuItems, salesService);

    static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        initializeMenu();

        System.out.println("Restaurant Managerへようこそ！");

        while (true) {

            System.out.println();
            System.out.println("==============================");
            System.out.println("   Restaurant Manager v0.2");
            System.out.println("==============================");
            System.out.println("1. メニュー一覧");
            System.out.println("2. 注文受付");
            System.out.println("3. 在庫確認");
            System.out.println("4. 売上確認");
            System.out.println("5. 注文履歴");
            System.out.println("0. 営業終了");

            int choice = readInt("操作を選択してください：");

            switch (choice) {

                case 1 -> showMenu();

                case 2 -> takeOrder();

                case 3 -> showStock();

                case 4 -> showSales();

                case 5 -> showOrderHistory();

                case 0 -> {

                    showSales();

                    if (!saveSalesToCSV()) {
                        System.out.println("保存に失敗しました。");
                        continue;
                    }

                    System.out.println("本日の営業を終了します。");

                    scanner.close();
                    return;
                }

                default ->
                        System.out.println("正しい番号を入力してください。");
            }
        }
    }

    // 商品情報の初期化
    static void initializeMenu() {

        menuItems.add(new MenuItem("焼き鳥", 180, 54, 30, "本"));
        menuItems.add(new MenuItem("唐揚げ", 500, 150, 20, "皿"));
        menuItems.add(new MenuItem("生ビール", 550, 165, 40, "杯"));
        menuItems.add(new MenuItem("枝豆", 350, 70, 25, "皿"));
        menuItems.add(new MenuItem("刺身盛り", 980, 392, 15, "皿"));

    }

    // 整数入力
    static int readInt(String message) {

        while (true) {

            System.out.print(message);

            if (scanner.hasNextInt()) {
                return scanner.nextInt();
            }

            if (!scanner.hasNext()) {
                return 0;
            }

            System.out.println("整数を入力してください。");
            scanner.next();
        }
    }

    // メニュー一覧
    static void showMenu() {

        System.out.println();
        System.out.println("【メニュー一覧】");

        for (int i = 0; i < menuItems.size(); i++) {

            MenuItem item = menuItems.get(i);

            System.out.println(
                    (i + 1) + ". "
                            + item.getName() + " "
                            + item.getSellingPrice() + "円"
            );
        }
    }

    // 注文受付
    static void takeOrder() {

        showMenu();

        int menuNumber =
                readInt("商品番号を入力してください（0で戻る）：");

        if (menuNumber == 0) {
            return;
        }

        if (menuNumber < 1 || menuNumber > menuItems.size()) {
            System.out.println("商品番号が正しくありません。");
            return;
        }

        int index = menuNumber - 1;

        MenuItem item = menuItems.get(index);

        if (item.getStock() == 0) {
            System.out.println("売り切れです。");
            return;
        }

        System.out.println(
                "現在の在庫："
                        + item.getStock()
                        + item.getUnit()
        );

        int quantity =
                readInt("注文数量を入力してください（0で戻る）：");

        if (quantity == 0) {
            return;
        }

        if (quantity < 0) {
            System.out.println("正の整数を入力してください。");
            return;
        }

        // 在庫チェック・販売処理
        if (!inventoryService.sellItem(index, quantity)) {
            System.out.println("在庫が不足しています。");
            return;
        }

// 注文インスタンスを生成
        Order order = new Order(item, quantity);

// 注文履歴に追加
        orderHistory.add(order);

// 売上計算
        int orderSales = order.getTotalPrice();
        int orderGrossProfit = order.getTotalProfit();

        // 注文結果
        System.out.println();
        System.out.println("【注文完了】");
        System.out.println("商品名：" + item.getName());
        System.out.println("注文数量：" + quantity + item.getUnit());
        System.out.println("注文金額：" + orderSales + "円");
        System.out.println("粗利益：" + orderGrossProfit + "円");

        System.out.println(
                "残り在庫：" + item.getStock() + item.getUnit()
        );

        System.out.println(
                "在庫状況：" + item.getStockStatus()
        );
    }

        // 在庫確認
        static void showStock() {

            System.out.println();
            System.out.println("【在庫一覧】");

            for (MenuItem item : inventoryService.getAllItems()) {

                System.out.println(
                        item.getName() + "："
                                + item.getStock()
                                + item.getUnit()
                                + "（" + item.getStockStatus() + "）"
                );
            }

            System.out.println();
            System.out.println("【在庫アラート】");

            System.out.println(
                    "在庫わずか："
                            + inventoryService.getLowStockItems().size()
                            + "商品"
            );

            System.out.println(
                    "売り切れ："
                            + inventoryService.getSoldOutItems().size()
                            + "商品"
            );
        }

    // 売上確認
    static void showSales() {

        System.out.println();
        System.out.println("【商品別売上】");

        for (MenuItem item : menuItems) {

            int quantity =
                    salesService.calculateSalesQuantity(item.getName());

            int sales = item.getSellingPrice() * quantity;

            System.out.println(
                    item.getName() + "："
                            + quantity + item.getUnit()
                            + " / " + sales + "円"
            );
        }

        System.out.println();
        System.out.println("【本日の営業結果】");

        System.out.println(
                "注文件数："
                        + salesService.getOrderCount() + "件"
        );

        System.out.println(
                "売上合計："
                        + salesService.calculateTotalSales() + "円"
        );

        System.out.println(
                "原価合計："
                        + salesService.calculateTotalCost() + "円"
        );

        System.out.println(
                "粗利益合計："
                        + salesService.calculateTotalGrossProfit() + "円"
        );

        if (salesService.calculateTotalSales() > 0) {

            System.out.printf(
                    "原価率：%.1f%%%n",
                    salesService.calculateCostRate()
            );

            System.out.printf(
                    "粗利益率：%.1f%%%n",
                    salesService.calculateGrossProfitMargin()
            );
        }
    }

        // CSV保存
        static boolean saveSalesToCSV() {

            try {

                Path filePath = csvExporter.exportSales();

                System.out.println("売上データを保存しました。");
                System.out.println("保存先：" + filePath);

                return true;

            } catch (IOException e) {

                System.out.println("CSV保存エラー：" + e.getMessage());

                return false;
            }
        }
    // 注文履歴の表示
    static void showOrderHistory() {

        System.out.println();
        System.out.println("【注文履歴】");

        if (orderHistory.isEmpty()) {
            System.out.println("注文履歴はありません。");
            return;
        }

        for (Order order : orderHistory) {

            System.out.println("--------------------------");

            System.out.println(
                    "注文日時：" + order.getFormattedTime()
            );

            System.out.println(
                    "商品名：" + order.getItemName()
            );

            System.out.println(
                    "注文数量："
                            + order.getQuantity()
                            + order.getUnit()
            );

            System.out.println(
                    "注文金額：" + order.getTotalPrice() + "円"
            );

            System.out.println(
                    "粗利益：" + order.getTotalProfit() + "円"
            );
        }

        System.out.println("--------------------------");
        System.out.println("注文件数：" + orderHistory.size() + "件");
    }
}