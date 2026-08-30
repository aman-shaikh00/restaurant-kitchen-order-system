package com.restaurant.service;

import com.restaurant.dto.KitchenOrderRequest;
import com.restaurant.dto.KitchenOrderResponse;
import com.restaurant.dto.OrderItemResponse;
import com.restaurant.entity.KitchenOrder;
import com.restaurant.entity.KitchenStation;
import com.restaurant.entity.OrderItem;
import com.restaurant.enums.OrderStatus;
import com.restaurant.repository.KitchenOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class KitchenOrderService {

    private final KitchenOrderRepository orderRepository;
    private final KitchenStationService stationService;

    // ---------------------------------------------------------
    // RECEIVE ORDER
    // ---------------------------------------------------------

    @Transactional
    public KitchenOrderResponse receiveOrder(
            KitchenOrderRequest request
    ) {

        if (orderRepository.existsByOrderNumber(
                request.orderNumber()
        )) {

            throw new RuntimeException(
                    "Order number already exists: "
                            + request.orderNumber()
            );
        }

        KitchenOrder order =
                new KitchenOrder();

        order.setOrderNumber(
                request.orderNumber()
        );

        order.setCustomerName(
                request.customerName()
        );

        order.setStatus(
                OrderStatus.PENDING
        );

        List<OrderItem> items =
                new ArrayList<>();

        for (var itemRequest : request.items()) {

            OrderItem item =
                    new OrderItem();

            item.setItemName(
                    itemRequest.itemName()
            );

            item.setQuantity(
                    itemRequest.quantity()
            );

            item.setOrder(order);

            items.add(item);
        }

        order.setItems(items);

        return toResponse(
                orderRepository.save(order)
        );
    }

    // ---------------------------------------------------------
    // GET ORDER
    // ---------------------------------------------------------

    @Transactional(readOnly = true)
    public KitchenOrderResponse getOrder(
            Long id
    ) {

        KitchenOrder order =
                orderRepository
                        .findOrderWithDetails(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Kitchen order not found with id: "
                                                + id
                                ));

        return toResponse(order);
    }

    // ---------------------------------------------------------
    // KITCHEN ORDER HISTORY
    // ---------------------------------------------------------

    @Transactional(readOnly = true)
    public Page<KitchenOrderResponse> getOrderHistory(
            Pageable pageable
    ) {

        return orderRepository
                .findAll(pageable)
                .map(this::toResponse);
    }

    // ---------------------------------------------------------
    // ORDERS BY STATUS
    // ---------------------------------------------------------

    @Transactional(readOnly = true)
    public Page<KitchenOrderResponse> getOrdersByStatus(
            OrderStatus status,
            Pageable pageable
    ) {

        return orderRepository
                .findOrdersByStatusOrdered(
                        status,
                        pageable
                )
                .map(this::toResponse);
    }

    // ---------------------------------------------------------
    // ASSIGN KITCHEN STATION
    // ---------------------------------------------------------

    @Transactional
    public KitchenOrderResponse assignStation(
            Long orderId,
            Long stationId
    ) {

        KitchenOrder order =
                findOrder(orderId);

        KitchenStation station =
                stationService.findStation(
                        stationId
                );

        if (!station.isActive()) {

            throw new RuntimeException(
                    "Cannot assign an inactive kitchen station"
            );
        }

        if (order.getStatus()
                == OrderStatus.READY) {

            throw new RuntimeException(
                    "Ready order cannot be assigned to another station"
            );
        }

        if (order.getStatus()
                == OrderStatus.CANCELLED) {

            throw new RuntimeException(
                    "Cancelled order cannot be assigned to a station"
            );
        }

        order.setStation(station);

        return toResponse(
                orderRepository.save(order)
        );
    }

    // ---------------------------------------------------------
    // START PREPARATION
    // ---------------------------------------------------------

    @Transactional
    public KitchenOrderResponse startPreparation(
            Long orderId
    ) {

        KitchenOrder order =
                findOrder(orderId);

        validateTransition(
                order,
                OrderStatus.PREPARING
        );

        if (order.getStation() == null) {

            throw new RuntimeException(
                    "Kitchen station must be assigned before preparation"
            );
        }

        order.setStatus(
                OrderStatus.PREPARING
        );

        return toResponse(
                orderRepository.save(order)
        );
    }

    // ---------------------------------------------------------
    // MARK ORDER READY
    // ---------------------------------------------------------

    @Transactional
    public KitchenOrderResponse markReady(
            Long orderId
    ) {

        KitchenOrder order =
                findOrder(orderId);

        validateTransition(
                order,
                OrderStatus.READY
        );

        order.setStatus(
                OrderStatus.READY
        );

        return toResponse(
                orderRepository.save(order)
        );
    }

    // ---------------------------------------------------------
    // CANCEL ORDER
    // ---------------------------------------------------------

    @Transactional
    public KitchenOrderResponse cancelOrder(
            Long orderId
    ) {

        KitchenOrder order =
                findOrder(orderId);

        validateTransition(
                order,
                OrderStatus.CANCELLED
        );

        order.setStatus(
                OrderStatus.CANCELLED
        );

        return toResponse(
                orderRepository.save(order)
        );
    }

    // ---------------------------------------------------------
    // STATE TRANSITION VALIDATION
    // ---------------------------------------------------------

    private void validateTransition(
            KitchenOrder order,
            OrderStatus targetStatus
    ) {

        OrderStatus currentStatus =
                order.getStatus();

        if (currentStatus == OrderStatus.READY) {

            throw new RuntimeException(
                    "Ready order cannot change status"
            );
        }

        if (currentStatus == OrderStatus.CANCELLED) {

            throw new RuntimeException(
                    "Cancelled order cannot change status"
            );
        }

        if (targetStatus == OrderStatus.PREPARING
                && currentStatus != OrderStatus.PENDING) {

            throw new RuntimeException(
                    "Only pending orders can start preparation"
            );
        }

        if (targetStatus == OrderStatus.READY
                && currentStatus != OrderStatus.PREPARING) {

            throw new RuntimeException(
                    "Only preparing orders can be marked ready"
            );
        }

        if (targetStatus == OrderStatus.CANCELLED
                && currentStatus != OrderStatus.PENDING
                && currentStatus != OrderStatus.PREPARING) {

            throw new RuntimeException(
                    "Only pending or preparing orders can be cancelled"
            );
        }
    }

    // ---------------------------------------------------------
    // FIND ORDER
    // ---------------------------------------------------------

    private KitchenOrder findOrder(
            Long id
    ) {

        return orderRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Kitchen order not found with id: "
                                        + id
                        ));
    }

    // ---------------------------------------------------------
    // ENTITY → DTO
    // ---------------------------------------------------------

    private KitchenOrderResponse toResponse(
            KitchenOrder order
    ) {

        List<OrderItemResponse> itemResponses =
                order.getItems()
                        .stream()
                        .map(item ->
                                new OrderItemResponse(
                                        item.getId(),
                                        item.getItemName(),
                                        item.getQuantity()
                                )
                        )
                        .toList();

        Long stationId = null;
        String stationName = null;

        if (order.getStation() != null) {

            stationId =
                    order.getStation().getId();

            stationName =
                    order.getStation().getName();
        }

        return new KitchenOrderResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getCustomerName(),
                order.getStatus(),
                stationId,
                stationName,
                itemResponses,
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }
}