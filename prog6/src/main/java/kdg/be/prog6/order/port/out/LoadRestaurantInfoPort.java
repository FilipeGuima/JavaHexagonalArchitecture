package kdg.be.prog6.order.port.out;

import java.util.Optional;
import java.util.UUID;

public interface LoadRestaurantInfoPort {
    Optional<Integer> findDefaultPreparationMinutes(UUID restaurantId);
    Optional<Boolean> isRestaurantOpen(UUID restaurantId);
}
