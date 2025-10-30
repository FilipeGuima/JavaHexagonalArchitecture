package kdg.be.prog6.order.port.in;

import kdg.be.prog6.order.adapter.in.response.OrderDto;

import java.util.Optional;
import java.util.UUID;

public interface FindOrderByIdQuery {
    Optional<OrderDto> findById(UUID orderId);
}
