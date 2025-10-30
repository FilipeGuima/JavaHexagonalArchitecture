package kdg.be.prog6.restaurant.port.in;

import kdg.be.prog6.restaurant.adapter.in.response.RestaurantDto;
import kdg.be.prog6.restaurant.domain.exceptions.DishNameNotUniqueException;
import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;

public interface UpdateDraftDishUseCase {
    RestaurantDto updateDraftDish(UpdateDraftDishCommand command)
            throws RestaurantNotFoundException, DishNameNotUniqueException, IllegalStateException;
}