package kdg.be.prog6.restaurant.port.in;

import kdg.be.prog6.restaurant.adapter.in.response.OwnerRestaurantDto;
import kdg.be.prog6.restaurant.domain.exceptions.DishNameNotUniqueException;
import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;

public interface UpdateDraftDishUseCase {
    OwnerRestaurantDto updateDraftDish(UpdateDraftDishCommand command)
            throws RestaurantNotFoundException, DishNameNotUniqueException, IllegalStateException;
}