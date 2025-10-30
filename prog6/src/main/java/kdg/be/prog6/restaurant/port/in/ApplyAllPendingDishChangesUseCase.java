package kdg.be.prog6.restaurant.port.in;

import kdg.be.prog6.restaurant.adapter.in.response.RestaurantDto;
import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;
import kdg.be.prog6.restaurant.domain.exceptions.TooManyPublishedDishesException;

public interface ApplyAllPendingDishChangesUseCase {
    RestaurantDto applyAllPendingDishChanges(ApplyAllPendingDishChangesCommand command) throws RestaurantNotFoundException, TooManyPublishedDishesException;
}
