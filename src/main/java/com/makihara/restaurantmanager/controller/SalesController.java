package com.makihara.restaurantmanager.controller;

import com.makihara.restaurantmanager.service.InventoryService;
import com.makihara.restaurantmanager.service.OrderService;
import com.makihara.restaurantmanager.service.SalesService;
import com.makihara.restaurantmanager.util.CsvExporter;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/sales")
public class SalesController {

    private final OrderService orderService;
    private final InventoryService inventoryService;

    // コンストラクタ
    public SalesController(
            OrderService orderService,
            InventoryService inventoryService) {

        this.orderService = orderService;
        this.inventoryService = inventoryService;
    }

    // 売上情報の取得
    @GetMapping
    public SalesResponse getSales() {

        SalesService salesService =
                new SalesService(orderService.getOrderHistory());

        int totalSales = salesService.calculateTotalSales();

        return new SalesResponse(
                salesService.getOrderCount(),
                totalSales,
                salesService.calculateTotalCost(),
                salesService.calculateTotalGrossProfit(),
                totalSales == 0
                        ? 0.0
                        : salesService.calculateCostRate(),
                totalSales == 0
                        ? 0.0
                        : salesService.calculateGrossProfitMargin()
        );
    }

    // CSVダウンロードAPI
    @GetMapping("/csv")
    public ResponseEntity<byte[]> downloadSalesCsv() {

        // 売上情報の取得
        SalesService salesService =
                new SalesService(orderService.getOrderHistory());

        // CSV出力クラスの生成
        CsvExporter csvExporter = new CsvExporter(
                inventoryService.getAllItems(),
                salesService
        );

        // Excelでの文字化け対策としてBOMを追加
        String csvData = "\uFEFF" + csvExporter.generateCsv();

        // 文字列をバイト配列に変換
        byte[] csvBytes =
                csvData.getBytes(StandardCharsets.UTF_8);

        // ファイル名の生成
        String fileName = csvExporter.generateFileName();

        // CSVファイルをレスポンスとして返す
        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + fileName + "\""
                )
                .contentType(
                        MediaType.parseMediaType(
                                "text/csv;charset=UTF-8"
                        )
                )
                .body(csvBytes);
    }

    // 売上レスポンス
    public record SalesResponse(
            int orderCount,
            int totalSales,
            int totalCost,
            int totalGrossProfit,
            double costRate,
            double grossProfitMargin
    ) {
    }
}