package kdg.be.prog6.restaurant.port.in;

import kdg.be.prog6.restaurant.adapter.in.response.RestaurantDto;

import java.util.Optional;
import java.util.UUID;

public interface FindRestaurantByIdQuery {
    Optional<RestaurantDto> findById(UUID restaurantId);
}
