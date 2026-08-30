package com.restaurant.dto;

import com.restaurant.enums.StationType;

public record KitchenStationResponse(

        Long id,

        String name,

        StationType type,

        boolean active
) {
}