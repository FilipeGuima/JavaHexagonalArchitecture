package kdg.be.prog6.order.port.out;

import kdg.be.prog6.common.events.payload.TimeRangePayload;

import java.time.DayOfWeek;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface LoadRestaurantInfoPort {
    Optional<Integer> findDefaultPreparationMinutes(UUID restaurantId);
    Optional<Boolean> isRestaurantOpen(UUID restaurantId);

    Optional<Map<DayOfWeek, TimeRangePayload>> findOpeningHours(UUID restaurantId);
}
