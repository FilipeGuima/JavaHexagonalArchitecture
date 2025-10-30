package kdg.be.prog6.restaurant.port.in;

import kdg.be.prog6.restaurant.adapter.in.response.OwnerRestaurantDto;
import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;
import kdg.be.prog6.restaurant.domain.exceptions.TooManyPublishedDishesException;

public interface ApplyAllPendingDishChangesUseCase {
    OwnerRestaurantDto applyAllPendingDishChanges(ApplyAllPendingDishChangesCommand command) throws RestaurantNotFoundException, TooManyPublishedDishesException;
}
