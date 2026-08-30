package com.restaurant.controller;

import com.restaurant.dto.KitchenStationRequest;
import com.restaurant.dto.KitchenStationResponse;
import com.restaurant.service.KitchenStationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stations")
@RequiredArgsConstructor
public class KitchenStationController {

    private final KitchenStationService stationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public KitchenStationResponse createStation(
            @Valid @RequestBody KitchenStationRequest request
    ) {
        return stationService.createStation(request);
    }

    @GetMapping
    public List<KitchenStationResponse> getAllStations() {
        return stationService.getAllStations();
    }

    @GetMapping("/active")
    public List<KitchenStationResponse> getActiveStations() {
        return stationService.getActiveStations();
    }

    @PutMapping("/{id}/activate")
    public KitchenStationResponse activateStation(
            @PathVariable Long id
    ) {
        return stationService.activateStation(id);
    }

    @PutMapping("/{id}/deactivate")
    public KitchenStationResponse deactivateStation(
            @PathVariable Long id
    ) {
        return stationService.deactivateStation(id);
    }
}