package com.restaurant.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record KitchenOrderRequest(

        @NotBlank(message = "Order number is required")
        String orderNumber,

        @NotBlank(message = "Customer name is required")
        String customerName,

        @NotEmpty(message = "At least one order item is required")
        List<@Valid OrderItemRequest> items
) {
}