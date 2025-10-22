package kdg.be.prog6.restaurant.port.in;

import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;
import kdg.be.prog6.restaurant.domain.exceptions.TooManyPublishedDishesException;

public interface ApplyAllPendingDishChangesUseCase {
    Restaurant applyAllPendingDishChanges(ApplyAllPendingDishChangesCommand command) throws RestaurantNotFoundException, TooManyPublishedDishesException;
}
