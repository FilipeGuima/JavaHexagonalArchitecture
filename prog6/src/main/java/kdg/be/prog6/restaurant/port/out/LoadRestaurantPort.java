package kdg.be.prog6.restaurant.port.out;

import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.domain.RestaurantId;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadRestaurantPort {
    List<Restaurant> loadAllRestaurants();

    Optional<Restaurant> loadById(RestaurantId restaurantId);

    Optional<Restaurant> loadByOwnerId(UUID ownerId);
}