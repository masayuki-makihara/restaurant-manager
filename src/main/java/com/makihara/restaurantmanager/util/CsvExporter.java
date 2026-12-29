package com.makihara.restaurantmanager.util;

import com.makihara.restaurantmanager.model.MenuItem;
import com.makihara.restaurantmanager.service.SalesService;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class CsvExporter {

    private final List<MenuItem> menuItems;
    private final SalesService salesService;

    // コンストラクタ
    public CsvExporter(
            List<MenuItem> menuItems,
            SalesService salesService) {

        this.menuItems = menuItems;
        this.salesService = salesService;
    }

    // CSVデータの生成
    public String generateCsv() {

        StringBuilder csv = new StringBuilder();

        // ヘッダー
        csv.append("商品名,販売単価,原価,販売数量,売上,粗利益,残り在庫");
        csv.append("\r\n");

        // 商品ごとの売上集計
        for (MenuItem item : menuItems) {

            int quantity =
                    salesService.calculateSalesQuantity(
                            item.getName()
                    );

            int sales =
                    item.getSellingPrice() * quantity;

            int profit =
                    item.getGrossProfit() * quantity;

            csv.append("\"")
                    .append(item.getName().replace("\"", "\"\""))
                    .append("\",")
                    .append(item.getSellingPrice()).append(",")
                    .append(item.getCost()).append(",")
                    .append(quantity).append(",")
                    .append(sales).append(",")
                    .append(profit).append(",")
                    .append(item.getStock())
                    .append("\r\n");
        }

        return csv.toString();
    }

    // ファイル名の生成
    public String generateFileName() {

        String dateTime = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")
        );

        return "sales_" + dateTime + ".csv";
    }

    // コンソール版のCSVファイル保存
    public Path exportSales() throws IOException {

        Path filePath = Path.of(generateFileName());

        Files.writeString(
                filePath,
                generateCsv(),
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE_NEW
        );

        return filePath.toAbsolutePath();
    }
}