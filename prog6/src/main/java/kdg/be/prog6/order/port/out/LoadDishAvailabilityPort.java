package kdg.be.prog6.order.port.out;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;

public interface LoadDishAvailabilityPort {
    Set<UUID> findAvailableDishIds(UUID restaurantId, Collection<UUID> dishIds);
}

