package kdg.be.prog6.order.port.out;

import kdg.be.prog6.order.domain.Order;

import java.util.Optional;
import java.util.UUID;

public interface LoadOrderPort {
    Optional<Order> loadById(UUID orderId);
}
