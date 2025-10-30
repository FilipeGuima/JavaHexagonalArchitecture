package kdg.be.prog6.order.adapter.out;

import kdg.be.prog6.order.port.out.LoadRestaurantInfoPort;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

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
}
