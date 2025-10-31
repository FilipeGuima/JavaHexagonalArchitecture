package kdg.be.prog6.order.adapter.in.response;

import kdg.be.prog6.common.Address;
import kdg.be.prog6.common.Coordinates;
import kdg.be.prog6.order.domain.OrderStatus;

import java.time.Instant;
import java.util.UUID;

public record OrderDto(
        UUID orderId,
        UUID restaurantId,
        String customerName,
        Address pickupAddress,
        Coordinates pickupCoordinates,
        Address deliveryAddress,
        Coordinates deliveryCoordinates,
        OrderStatus status,
        Instant createdAt,
        Instant updatedAt,
        String rejectionReason,
        Coordinates courierLocation
) {}
