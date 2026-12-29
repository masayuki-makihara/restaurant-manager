package com.makihara.restaurantmanager.util;

import com.makihara.restaurantmanager.model.MenuItem;
import com.makihara.restaurantmanager.service.SalesService;
import java.io.BufferedWriter;
import java.io.IOException;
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

    // CSV出力
    public Path exportSales() throws IOException {

        String dateTime = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")
        );

        Path filePath = Path.of("sales_" + dateTime + ".csv");

        try (BufferedWriter writer = Files.newBufferedWriter(
                filePath, StandardOpenOption.CREATE_NEW)) {

            writer.write(
                    "商品名,販売単価,原価,販売数量,売上,粗利益,残り在庫"
            );

            writer.newLine();

            for (MenuItem item : menuItems) {

                int quantity =
                        salesService.calculateSalesQuantity(
                                item.getName()
                        );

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
        }

        return filePath.toAbsolutePath();
    }
}