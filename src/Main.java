import java.util.Scanner;
import java.util.ArrayList;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Main {

    // 商品一覧
    static final ArrayList<MenuItem> menuItems = new ArrayList<>();

    // 商品別販売数量
    static final ArrayList<Integer> salesQuantities = new ArrayList<>();

    // 累計売上
    static int totalSales = 0;
    static int totalGrossProfit = 0;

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
            System.out.println("0. 営業終了");

            int choice = readInt("操作を選択してください：");

            switch (choice) {

                case 1 -> showMenu();

                case 2 -> takeOrder();

                case 3 -> showStock();

                case 4 -> showSales();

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

        for (int i = 0; i < menuItems.size(); i++) {
            salesQuantities.add(0);
        }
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

        // MenuItemクラスの販売処理を呼び出す
        if (!item.sell(quantity)) {
            System.out.println("在庫が不足しています。");
            return;
        }

        // 売上計算
        int orderSales = item.getSellingPrice() * quantity;
        int orderGrossProfit = item.getGrossProfit() * quantity;

        // 累計更新
        totalSales += orderSales;
        totalGrossProfit += orderGrossProfit;

        salesQuantities.set(
                index,
                salesQuantities.get(index) + quantity
        );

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

        for (MenuItem item : menuItems) {

            System.out.println(
                    item.getName() + "："
                            + item.getStock()
                            + item.getUnit()
                            + "（" + item.getStockStatus() + "）"
            );
        }
    }

    // 売上確認
    static void showSales() {

        System.out.println();
        System.out.println("【商品別売上】");

        for (int i = 0; i < menuItems.size(); i++) {

            MenuItem item = menuItems.get(i);

            int quantity = salesQuantities.get(i);
            int sales = item.getSellingPrice() * quantity;

            System.out.println(
                    item.getName() + "："
                            + quantity + item.getUnit()
                            + " / " + sales + "円"
            );
        }

        int totalCost = totalSales - totalGrossProfit;

        System.out.println();
        System.out.println("【本日の営業結果】");
        System.out.println("売上合計：" + totalSales + "円");
        System.out.println("原価合計：" + totalCost + "円");
        System.out.println("粗利益合計：" + totalGrossProfit + "円");

        if (totalSales > 0) {

            double costRate =
                    (double) totalCost / totalSales * 100;

            double grossProfitMargin =
                    (double) totalGrossProfit / totalSales * 100;

            System.out.printf("原価率：%.1f%%%n", costRate);
            System.out.printf("粗利益率：%.1f%%%n", grossProfitMargin);
        }
    }

    // CSV保存
    static boolean saveSalesToCSV() {

        String dateTime = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")
        );

        Path filePath = Path.of("sales_" + dateTime + ".csv");

        try (BufferedWriter writer = Files.newBufferedWriter(
                filePath, StandardOpenOption.CREATE_NEW)) {

            writer.write("商品名,販売単価,原価,販売数量,売上,粗利益,残り在庫");
            writer.newLine();

            for (int i = 0; i < menuItems.size(); i++) {

                MenuItem item = menuItems.get(i);

                int quantity = salesQuantities.get(i);

                int sales =
                        item.getSellingPrice() * quantity;

                int profit =
                        item.getGrossProfit() * quantity;

                writer.write(
                        item.getName() + ","
                                + item.getSellingPrice() + ","
                                + item.getCost() + ","
                                + quantity + ","
                                + sales + ","
                                + profit + ","
                                + item.getStock()
                );

                writer.newLine();
            }

        } catch (IOException e) {

            System.out.println("CSV保存エラー：" + e.getMessage());
            return false;
        }

        System.out.println("売上データを保存しました。");
        System.out.println("保存先：" + filePath.toAbsolutePath());

        return true;
    }
}