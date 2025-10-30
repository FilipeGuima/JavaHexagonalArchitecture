package kdg.be.prog6.restaurant.core;

import kdg.be.prog6.restaurant.adapter.in.response.RestaurantDto;
import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.domain.RestaurantId;
import kdg.be.prog6.restaurant.port.in.FindRestaurantByIdQuery;
import kdg.be.prog6.restaurant.port.out.LoadRestaurantPort;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class FindRestaurantByIdQueryImpl implements FindRestaurantByIdQuery {

    private final LoadRestaurantPort loadRestaurantPort;

    public FindRestaurantByIdQueryImpl(LoadRestaurantPort loadRestaurantPort) {
        this.loadRestaurantPort = loadRestaurantPort;
    }

    @Override
    public Optional<RestaurantDto> findById(UUID restaurantId) {
        if (restaurantId == null) return Optional.empty();
        return loadRestaurantPort.loadById(new RestaurantId(restaurantId)).map(RestaurantDtoMapper::toDto);
    }
}
