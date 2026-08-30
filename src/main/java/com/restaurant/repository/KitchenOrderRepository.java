package com.restaurant.repository;

import com.restaurant.entity.KitchenOrder;
import com.restaurant.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface KitchenOrderRepository
        extends JpaRepository<KitchenOrder, Long> {

    boolean existsByOrderNumber(
            String orderNumber
    );

    Optional<KitchenOrder> findByOrderNumber(
            String orderNumber
    );

    Page<KitchenOrder> findByStatus(
            OrderStatus status,
            Pageable pageable
    );

    Page<KitchenOrder> findByStationId(
            Long stationId,
            Pageable pageable
    );

    @Query("""
            SELECT DISTINCT o
            FROM KitchenOrder o
            LEFT JOIN FETCH o.station
            LEFT JOIN FETCH o.items
            WHERE o.id = :orderId
            """)
    Optional<KitchenOrder> findOrderWithDetails(
            Long orderId
    );

    @Query("""
            SELECT DISTINCT o
            FROM KitchenOrder o
            LEFT JOIN FETCH o.station
            WHERE o.status = :status
            ORDER BY o.createdAt ASC
            """)
    Page<KitchenOrder> findOrdersByStatusOrdered(
            OrderStatus status,
            Pageable pageable
    );
}