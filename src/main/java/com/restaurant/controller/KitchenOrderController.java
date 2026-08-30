package com.restaurant.controller;

import com.restaurant.dto.KitchenOrderRequest;
import com.restaurant.dto.KitchenOrderResponse;
import com.restaurant.enums.OrderStatus;
import com.restaurant.service.KitchenOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class KitchenOrderController {

    private final KitchenOrderService orderService;

    @PostMapping
    public KitchenOrderResponse receiveOrder(
            @Valid @RequestBody KitchenOrderRequest request
    ) {
        return orderService.receiveOrder(request);
    }

    @GetMapping("/{id}")
    public KitchenOrderResponse getOrder(
            @PathVariable Long id
    ) {
        return orderService.getOrder(id);
    }

    @GetMapping("/history")
    public Page<KitchenOrderResponse> getOrderHistory(
            Pageable pageable
    ) {
        return orderService.getOrderHistory(
                pageable
        );
    }

    @GetMapping("/status/{status}")
    public Page<KitchenOrderResponse> getOrdersByStatus(
            @PathVariable OrderStatus status,
            Pageable pageable
    ) {
        return orderService.getOrdersByStatus(
                status,
                pageable
        );
    }

    @PutMapping("/{orderId}/station/{stationId}")
    public KitchenOrderResponse assignStation(
            @PathVariable Long orderId,
            @PathVariable Long stationId
    ) {
        return orderService.assignStation(
                orderId,
                stationId
        );
    }

    @PutMapping("/{orderId}/start")
    public KitchenOrderResponse startPreparation(
            @PathVariable Long orderId
    ) {
        return orderService.startPreparation(
                orderId
        );
    }

    @PutMapping("/{orderId}/ready")
    public KitchenOrderResponse markReady(
            @PathVariable Long orderId
    ) {
        return orderService.markReady(
                orderId
        );
    }

    @PutMapping("/{orderId}/cancel")
    public KitchenOrderResponse cancelOrder(
            @PathVariable Long orderId
    ) {
        return orderService.cancelOrder(
                orderId
        );
    }
}