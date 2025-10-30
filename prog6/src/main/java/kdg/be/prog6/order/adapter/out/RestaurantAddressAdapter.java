package kdg.be.prog6.order.adapter.out;

import kdg.be.prog6.order.port.out.LoadRestaurantAddressPort;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class RestaurantAddressAdapter implements LoadRestaurantAddressPort {

    private final RestaurantInfoProjectionRepository repository;

    public RestaurantAddressAdapter(RestaurantInfoProjectionRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<String> findAddress(UUID restaurantId) {
        return repository.findByRestaurantId(restaurantId).map(RestaurantInfoProjectionJpaEntity::getAddress);
    }
}
