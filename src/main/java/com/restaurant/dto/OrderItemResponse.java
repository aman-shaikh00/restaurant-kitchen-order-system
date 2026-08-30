package com.restaurant.dto;

public record OrderItemResponse(

        Long id,

        String itemName,

        Integer quantity
) {
}