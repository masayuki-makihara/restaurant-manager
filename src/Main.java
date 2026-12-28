import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        // メニュー情報
        String menuName = "焼き鳥";
        int sellingPrice = 180;
        int cost = 54;
        int initialStock = 30;
        int stock = initialStock;

        // 売上情報の初期化
        int totalSales = 0;
        int totalGrossProfit = 0;
        int totalSalesQuantity = 0;

        int grossProfit = sellingPrice - cost;

        System.out.println("Restaurant Managerへようこそ！");

        // 連続注文処理
        while (true) {

            System.out.println();
            System.out.println("【メニュー情報】");
            System.out.println("メニュー名：" + menuName);
            System.out.println("販売価格：" + sellingPrice + "円");
            System.out.println("現在の在庫：" + stock + "本");

            System.out.print("注文数量を入力してください（0で営業終了）：");

            // 整数チェック
            if (!scanner.hasNextInt()) {
                System.out.println("整数を入力してください。");
                scanner.next();
                continue;
            }

            int salesQuantity = scanner.nextInt();

            // 営業終了
            if (salesQuantity == 0) {
                break;
            }

            // マイナスチェック
            if (salesQuantity < 0) {
                System.out.println("1以上の整数を入力してください。");
                continue;
            }

            // 在庫チェック
            if (salesQuantity > stock) {
                System.out.println("在庫が不足しています。");
                continue;
            }

            // 売上計算
            int orderSales = sellingPrice * salesQuantity;
            int orderGrossProfit = grossProfit * salesQuantity;

            // 在庫更新
            stock -= salesQuantity;

            // 累計更新
            totalSales += orderSales;
            totalGrossProfit += orderGrossProfit;
            totalSalesQuantity += salesQuantity;

            // 注文結果
            System.out.println();
            System.out.println("【注文完了】");
            System.out.println("注文数量：" + salesQuantity + "本");
            System.out.println("注文金額：" + orderSales + "円");
            System.out.println("粗利益：" + orderGrossProfit + "円");
            System.out.println("残り在庫：" + stock + "本");

            // 在庫判定
            if (stock == 0) {
                System.out.println("在庫状況：売り切れ");
            } else if (stock <= 5) {
                System.out.println("在庫状況：在庫わずか");
            } else {
                System.out.println("在庫状況：販売可能");
            }
        }

        // 営業終了後の集計
        System.out.println();
        System.out.println("【本日の営業結果】");
        System.out.println("販売数量合計：" + totalSalesQuantity + "本");
        System.out.println("売上合計：" + totalSales + "円");
        System.out.println("粗利益合計：" + totalGrossProfit + "円");
        System.out.println("残り在庫：" + stock + "本");

        if (totalSales > 0) {

            double grossProfitMargin =
                    (double) totalGrossProfit / totalSales * 100;

            System.out.printf("粗利益率：%.1f%%%n", grossProfitMargin);
        }

        System.out.println("本日の営業を終了します。");

        scanner.close();
    }
}