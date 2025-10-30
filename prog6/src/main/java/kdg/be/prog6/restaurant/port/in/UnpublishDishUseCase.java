package kdg.be.prog6.restaurant.port.in;

import kdg.be.prog6.restaurant.adapter.in.response.RestaurantDto;
import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;

public interface UnpublishDishUseCase {
    RestaurantDto unpublishDish(UnpublishDishCommand command) throws RestaurantNotFoundException;
}
