import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        // システム名
        System.out.println("Restaurant Managerへようこそ！");

        Scanner scanner = new Scanner(System.in);

        // メニュー情報の登録
        String menuName = "焼き鳥";
        int sellingPrice = 180;
        int cost = 54;
        int initialStock = 30;
        System.out.print("注文数量を入力してください：");

// 整数チェック
        if (!scanner.hasNextInt()) {
            System.out.println("整数を入力してください。");
            return;
        }

        int salesQuantity = scanner.nextInt();

// 下限チェック
        if (salesQuantity <= 0) {
            System.out.println("1以上の整数を入力してください。");
            return;
        }

// 上限チェック
        if (salesQuantity > initialStock) {
            System.out.println("在庫が不足しています。");
            return;
        }

        int stock = initialStock - salesQuantity;
        boolean isAvailable = stock > 0;
        String stockStatus;

        // 原価率の計算
        double costRate = (double) cost / sellingPrice * 100;

        // 粗利益の計算
        int grossProfit = sellingPrice - cost;

        // 粗利益率の計算
        double grossProfitMargin =
                (double) grossProfit / sellingPrice * 100;

        int totalSales = sellingPrice * salesQuantity;
        int totalGrossProfit = grossProfit * salesQuantity;


        if (stock == 0) {
            stockStatus = "売り切れ";
        } else if (stock <= 5) {
            stockStatus = "在庫わずか";
        } else {
            stockStatus = "販売可能";
        }
         System.out.println();
         System.out.println("[メニュー情報]");
         System.out.println("メニュー名: "+ menuName);
         System.out.println("販売価格: "+ sellingPrice + "円");
         System.out.println("原価: " + cost + "円" );
         System.out.println("原価率: " + costRate + "%");
         System.out.println("粗利益: " + grossProfit +"円");
         System.out.println("粗利益率: "+ grossProfitMargin + "%");
         System.out.println();
         System.out.println("[売上情報]");
         System.out.println("販売数量: "+ salesQuantity + "本");
         System.out.println("売上合計: " + totalSales + "円");
         System.out.println("粗利益合計: " + totalGrossProfit + "円");
         System.out.println();
         System.out.println("[在庫情報]");
         System.out.println("初期在庫数: "+ initialStock + "本");
         System.out.println("現在の在庫数: "+ stock + "本");
         System.out.println("販売可能: " + isAvailable);
         System.out.println("在庫状況: " + stockStatus);

         scanner.close();
    }
}

