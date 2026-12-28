import java.util.Scanner;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Main {

    // 商品情報
    static String[] menuNames = {
            "焼き鳥", "唐揚げ", "生ビール", "枝豆", "刺身盛り"
    };

    static int[] sellingPrices = {
            180, 500, 550, 350, 980
    };

    static int[] costs = {
            54, 150, 165, 70, 392
    };

    static int[] stocks = {
            30, 20, 40, 25, 15
    };

    static String[] units = {
            "本", "皿", "杯", "皿", "皿"
    };

    // 商品別販売数量
    static int[] salesQuantities = new int[menuNames.length];

    // 累計売上・粗利益
    static int totalSales = 0;
    static int totalGrossProfit = 0;

    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        System.out.println("Restaurant Managerへようこそ！");

        while (true) {

            System.out.println();
            System.out.println("==============================");
            System.out.println("     Restaurant Manager");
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
                        System.out.println("保存できなかったため、メニューに戻ります。");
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

    // 整数入力・入力チェック
    static int readInt(String message) {

        while (true) {

            System.out.print(message);

            if (scanner.hasNextInt()) {
                return scanner.nextInt();
            }

            if (!scanner.hasNext()) {
                System.out.println("入力を終了します。");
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

        for (int i = 0; i < menuNames.length; i++) {

            System.out.println(
                    (i + 1) + ". "
                            + menuNames[i] + " "
                            + sellingPrices[i] + "円"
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

        if (menuNumber < 1 || menuNumber > menuNames.length) {
            System.out.println("商品番号が正しくありません。");
            return;
        }

        int index = menuNumber - 1;

        if (stocks[index] == 0) {
            System.out.println("売り切れです。");
            return;
        }

        System.out.println(
                "現在の在庫："
                        + stocks[index]
                        + units[index]
        );

        int quantity =
                readInt("注文数量を入力してください（0で戻る）：");

        if (quantity == 0) {
            return;
        }

        if (quantity < 0) {
            System.out.println("1以上の整数を入力してください。");
            return;
        }

        if (quantity > stocks[index]) {
            System.out.println("在庫が不足しています。");
            return;
        }

        // 注文金額・粗利益計算
        int orderSales = sellingPrices[index] * quantity;

        int orderGrossProfit =
                (sellingPrices[index] - costs[index]) * quantity;

        // 在庫・売上更新
        stocks[index] -= quantity;
        salesQuantities[index] += quantity;

        totalSales += orderSales;
        totalGrossProfit += orderGrossProfit;

        // 注文結果
        System.out.println();
        System.out.println("【注文完了】");
        System.out.println("商品名：" + menuNames[index]);
        System.out.println("注文数量：" + quantity + units[index]);
        System.out.println("注文金額：" + orderSales + "円");
        System.out.println("粗利益：" + orderGrossProfit + "円");
        System.out.println("残り在庫：" + stocks[index] + units[index]);

        if (stocks[index] == 0) {
            System.out.println("在庫状況：売り切れ");
        } else if (stocks[index] <= 5) {
            System.out.println("在庫状況：在庫わずか");
        }
    }

    // 在庫確認
    static void showStock() {

        System.out.println();
        System.out.println("【在庫一覧】");

        for (int i = 0; i < menuNames.length; i++) {

            String status;

            if (stocks[i] == 0) {
                status = "売り切れ";

            } else if (stocks[i] <= 5) {
                status = "在庫わずか";

            } else {
                status = "販売可能";
            }

            System.out.println(
                    menuNames[i] + "："
                            + stocks[i] + units[i]
                            + "（" + status + "）"
            );
        }
    }

    // 売上確認
    static void showSales() {

        System.out.println();
        System.out.println("【商品別売上】");

        for (int i = 0; i < menuNames.length; i++) {

            int sales = sellingPrices[i] * salesQuantities[i];

            System.out.println(
                    menuNames[i] + "："
                            + salesQuantities[i] + units[i]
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
    // 売上データをCSVファイルに保存
    static boolean saveSalesToCSV() {

        // 現在日時を取得
        LocalDateTime now = LocalDateTime.now();

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

        String dateTime = now.format(formatter);

        // ファイル名を作成
        String fileName = "sales_" + dateTime + ".csv";

        Path filePath = Path.of(fileName);

        // ファイルへの書き込み
        try (BufferedWriter writer = Files.newBufferedWriter(
                filePath, StandardOpenOption.CREATE_NEW)) {

            // ヘッダー
            writer.write("商品名,販売単価,原価,販売数量,売上,粗利益,残り在庫");
            writer.newLine();

            // 商品ごとの売上情報
            for (int i = 0; i < menuNames.length; i++) {

                int sales =
                        sellingPrices[i] * salesQuantities[i];

                int profit =
                        (sellingPrices[i] - costs[i]) * salesQuantities[i];

                writer.write(
                        menuNames[i] + ","
                                + sellingPrices[i] + ","
                                + costs[i] + ","
                                + salesQuantities[i] + ","
                                + sales + ","
                                + profit + ","
                                + stocks[i]
                );

                writer.newLine();
            }

        } catch (IOException e) {

            System.out.println("CSVファイルの保存に失敗しました。");
            System.out.println(e.getMessage());
            return false;
        }

        System.out.println();
        System.out.println("売上データを保存しました。");
        System.out.println("保存先：" + filePath.toAbsolutePath());

        return true;
    }
}