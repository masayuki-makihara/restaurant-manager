public class Main {

    public static void main(String[] args) {

        // システム名
        System.out.println("Restaurant Managerへようこそ！");

        // メニュー情報の登録
        String menuName = "焼き鳥";
        int sellingPrice = 180;
        int cost = 54;
        int stock = 30;
        boolean isAvailable = true;

        // 原価率の計算
        double costRate = (double) cost / sellingPrice * 100;

        // 粗利益の計算
        int grossProfit = sellingPrice - cost;

        // 粗利益率の計算
        double grossProfitMargin =
                (double) grossProfit / sellingPrice * 100;

        int totalSales = sellingPrice * stock;
        int totalGrossProfit = grossProfit * stock;

        System.out.println("売上合計：" + totalSales + "円");
        System.out.println("粗利益合計：" + totalGrossProfit + "円");


    }
}

