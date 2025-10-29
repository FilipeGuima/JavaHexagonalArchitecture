package kdg.be.prog6.order.port.out;

import kdg.be.prog6.order.domain.Order;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadOrderPort {
    Optional<Order> loadById(UUID orderId);

    List<Order> loadAllOrders();

    List<Order> loadPendingOrdersOlderThan(Instant cutoff);

    long countAcceptedByRestaurant(UUID restaurantId);
}
