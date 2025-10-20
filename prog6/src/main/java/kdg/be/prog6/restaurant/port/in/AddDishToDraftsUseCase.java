package kdg.be.prog6.restaurant.port.in;

import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;

public interface AddDishToDraftsUseCase {
    Restaurant addDishToDrafts(AddDishToDraftsCommand command) throws RestaurantNotFoundException;
}