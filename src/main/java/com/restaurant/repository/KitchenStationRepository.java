package com.restaurant.repository;

import com.restaurant.entity.KitchenStation;
import com.restaurant.enums.StationType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface KitchenStationRepository
        extends JpaRepository<KitchenStation, Long> {

    boolean existsByName(String name);

    Optional<KitchenStation> findByName(
            String name
    );

    List<KitchenStation> findByActiveTrue();

    List<KitchenStation> findByType(
            StationType type
    );
}