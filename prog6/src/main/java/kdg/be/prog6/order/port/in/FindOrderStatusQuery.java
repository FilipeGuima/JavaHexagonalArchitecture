package kdg.be.prog6.order.port.in;

import kdg.be.prog6.order.adapter.in.response.OrderTrackingDto;

import java.util.Optional;
import java.util.UUID;

public interface FindOrderStatusQuery {
    Optional<OrderTrackingDto> findOrderStatus(UUID orderId);
}

