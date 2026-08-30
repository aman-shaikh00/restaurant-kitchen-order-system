package com.restaurant.dto;

import com.restaurant.enums.StationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record KitchenStationRequest(

        @NotBlank(message = "Station name is required")
        String name,

        @NotNull(message = "Station type is required")
        StationType type
) {
}