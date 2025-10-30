package kdg.be.prog6.order.port.out;

import java.util.Optional;
import java.util.UUID;

public interface LoadRestaurantAddressPort {
    Optional<String> findAddress(UUID restaurantId);
}

