package kdg.be.prog6.order.adapter.out;

import kdg.be.prog6.order.port.out.LoadDishAvailabilityPort;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class DishAvailabilityProjectionAdapter implements LoadDishAvailabilityPort {

    private final DishAvailabilityProjectionRepository repository;

    public DishAvailabilityProjectionAdapter(DishAvailabilityProjectionRepository repository) {
        this.repository = repository;
    }

    @Override
    public Set<UUID> findAvailableDishIds(UUID restaurantId, Collection<UUID> dishIds) {
        return repository.findAllByRestaurantIdAndDishIds(restaurantId, dishIds)
                .stream()
                .filter(DishAvailabilityProjectionJpaEntity::isAvailable)
                .map(DishAvailabilityProjectionJpaEntity::getDishId)
                .collect(Collectors.toSet());
    }
}

