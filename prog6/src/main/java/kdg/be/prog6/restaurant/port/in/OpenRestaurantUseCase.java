package kdg.be.prog6.restaurant.port.in;

import kdg.be.prog6.restaurant.adapter.in.response.RestaurantDto;

public interface OpenRestaurantUseCase {
    RestaurantDto openRestaurant(OpenRestaurantCommand command);
}