package kdg.be.prog6.order.adapter.out;

import kdg.be.prog6.common.events.payload.TimeRangePayload;
import kdg.be.prog6.order.port.out.LoadRestaurantInfoPort;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class RestaurantInfoProjectionAdapter implements LoadRestaurantInfoPort {

    private final RestaurantInfoProjectionRepository repository;

    public RestaurantInfoProjectionAdapter(RestaurantInfoProjectionRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Integer> findDefaultPreparationMinutes(UUID restaurantId) {
        return repository.findByRestaurantId(restaurantId)
                .map(RestaurantInfoProjectionJpaEntity::getDefaultPreparationMinutes);
    }

    @Override
    public Optional<Boolean> isRestaurantOpen(UUID restaurantId) {
        return repository.findByRestaurantId(restaurantId)
                .map(RestaurantInfoProjectionJpaEntity::isOpen);
    }

    @Override
    public Optional<Map<DayOfWeek, TimeRangePayload>> findOpeningHours(UUID restaurantId) {
        return repository.findByRestaurantId(restaurantId)
                .map(entity -> {
                    if (entity.getOpeningHours() == null) {
                        return Map.<DayOfWeek, TimeRangePayload>of();
                    }
                    return entity.getOpeningHours().stream()
                            .collect(Collectors.toMap(
                                    OpeningHourProjectionEmbeddable::getDay,
                                    e -> new TimeRangePayload(e.getOpen(), e.getClose())
                            ));
                });
    }
}
