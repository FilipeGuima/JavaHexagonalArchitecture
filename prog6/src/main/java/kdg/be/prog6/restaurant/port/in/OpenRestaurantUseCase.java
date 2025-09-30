package kdg.be.prog6.restaurant.port.in;

import kdg.be.prog6.restaurant.domain.Restaurant;

public interface OpenRestaurantUseCase {
    Restaurant openRestaurant(OpenRestaurantCommand command);
}
