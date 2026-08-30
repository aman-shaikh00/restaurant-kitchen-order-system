package com.restaurant.service;

import com.restaurant.dto.KitchenStationRequest;
import com.restaurant.dto.KitchenStationResponse;
import com.restaurant.entity.KitchenStation;
import com.restaurant.repository.KitchenStationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class KitchenStationService {

    private final KitchenStationRepository stationRepository;

    @Transactional
    public KitchenStationResponse createStation(
            KitchenStationRequest request
    ) {

        if (stationRepository.existsByName(
                request.name()
        )) {

            throw new RuntimeException(
                    "Kitchen station already exists: "
                            + request.name()
            );
        }

        KitchenStation station =
                new KitchenStation();

        station.setName(
                request.name()
        );

        station.setType(
                request.type()
        );

        station.setActive(true);

        return toResponse(
                stationRepository.save(station)
        );
    }

    @Transactional(readOnly = true)
    public List<KitchenStationResponse> getAllStations() {

        return stationRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<KitchenStationResponse> getActiveStations() {

        return stationRepository
                .findByActiveTrue()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public KitchenStationResponse deactivateStation(
            Long id
    ) {

        KitchenStation station =
                findStation(id);

        station.setActive(false);

        return toResponse(
                stationRepository.save(station)
        );
    }

    @Transactional
    public KitchenStationResponse activateStation(
            Long id
    ) {

        KitchenStation station =
                findStation(id);

        station.setActive(true);

        return toResponse(
                stationRepository.save(station)
        );
    }

    public KitchenStation findStation(Long id) {

        return stationRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Kitchen station not found with id: "
                                        + id
                        ));
    }

    private KitchenStationResponse toResponse(
            KitchenStation station
    ) {

        return new KitchenStationResponse(
                station.getId(),
                station.getName(),
                station.getType(),
                station.isActive()
        );
    }
}