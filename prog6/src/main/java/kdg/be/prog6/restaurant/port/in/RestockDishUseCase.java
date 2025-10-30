package kdg.be.prog6.restaurant.port.in;

import kdg.be.prog6.restaurant.adapter.in.response.RestaurantDto;
import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;

public interface RestockDishUseCase {
    RestaurantDto restockDish(RestockDishCommand command) throws RestaurantNotFoundException;
}
