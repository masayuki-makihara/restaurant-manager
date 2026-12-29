package com.makihara.restaurantmanager.controller;

import com.makihara.restaurantmanager.model.Order;
import com.makihara.restaurantmanager.service.OrderService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // 注文登録API
    @PostMapping
    public ResponseEntity<?> createOrder(
            @RequestBody OrderRequest request) {

        if (request.menuId() == null
                || request.quantity() == null) {

            return ResponseEntity.badRequest().body(
                    Map.of("error", "商品番号と注文数量は必須です。")
            );
        }

        try {

            Order order = orderService.createOrder(
                    request.menuId().intValueExact(),
                    request.quantity().intValueExact()
            );

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(toResponse(order));

        } catch (ArithmeticException e) {

            return ResponseEntity.badRequest().body(
                    Map.of("error", "整数の範囲内で入力してください。")
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest().body(
                    Map.of("error", e.getMessage())
            );

        } catch (IllegalStateException e) {

            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // 注文履歴取得API
    @GetMapping
    public List<OrderResponse> getOrders() {

        return orderService.getOrderHistory()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // 注文情報をDTOに変換
    private OrderResponse toResponse(Order order) {

        return new OrderResponse(
                order.getItemName(),
                order.getQuantity(),
                order.getUnit(),
                order.getTotalPrice(),
                order.getFormattedTime()
        );
    }

    // リクエストDTO
    public record OrderRequest(
            BigDecimal menuId,
            BigDecimal quantity
    ) {
    }

    // レスポンスDTO
    public record OrderResponse(
            String itemName,
            int quantity,
            String unit,
            int totalPrice,
            String orderTime
    ) {
    }
}