package com.restaurant.dto;

import com.restaurant.enums.OrderStatus;

import java.time.LocalDateTime;
import java.util.List;

public record KitchenOrderResponse(

        Long id,

        String orderNumber,

        String customerName,

        OrderStatus status,

        Long stationId,

        String stationName,

        List<OrderItemResponse> items,

        LocalDateTime createdAt,

        LocalDateTime updatedAt
) {
}