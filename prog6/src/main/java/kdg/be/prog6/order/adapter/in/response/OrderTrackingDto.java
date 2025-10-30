package kdg.be.prog6.order.adapter.in.response;

import kdg.be.prog6.common.Coordinates;
import kdg.be.prog6.order.domain.OrderStatus;

import java.util.UUID;

public record OrderTrackingDto(
        UUID orderId,
        OrderStatus status,
        String rejectionReason,
        Coordinates courierLocation
) {}
