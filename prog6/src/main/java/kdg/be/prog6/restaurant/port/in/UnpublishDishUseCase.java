package kdg.be.prog6.restaurant.port.in;

import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;

public interface UnpublishDishUseCase {
    Restaurant unpublishDish(UnpublishDishCommand command) throws RestaurantNotFoundException;
}

