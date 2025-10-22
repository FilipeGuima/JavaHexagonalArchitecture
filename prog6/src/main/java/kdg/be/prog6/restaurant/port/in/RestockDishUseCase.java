package kdg.be.prog6.restaurant.port.in;

import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;

public interface RestockDishUseCase {
    Restaurant restockDish(RestockDishCommand command) throws RestaurantNotFoundException;
}
