package kdg.be.prog6.restaurant.port.in;

import kdg.be.prog6.restaurant.adapter.in.response.OwnerRestaurantDto;

public interface OpenRestaurantUseCase {
    OwnerRestaurantDto openRestaurant(OpenRestaurantCommand command);
}