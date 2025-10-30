package kdg.be.prog6.order.port.out;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;

public interface LoadDishAvailabilityPort {
    Map<UUID, String> getDishStatuses(UUID restaurantId, Collection<UUID> dishIds);
}
