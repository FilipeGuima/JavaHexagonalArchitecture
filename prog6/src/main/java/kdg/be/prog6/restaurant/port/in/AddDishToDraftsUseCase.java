package kdg.be.prog6.restaurant.port.in;

import kdg.be.prog6.restaurant.adapter.in.response.OwnerRestaurantDto;
import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;

public interface AddDishToDraftsUseCase {
    OwnerRestaurantDto addDishToDrafts(AddDishToDraftsCommand command) throws RestaurantNotFoundException;
}