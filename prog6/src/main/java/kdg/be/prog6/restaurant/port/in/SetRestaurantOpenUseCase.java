package kdg.be.prog6.restaurant.port.in;

import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;

public interface SetRestaurantOpenUseCase {
    Restaurant setRestaurantOpen(SetRestaurantOpenCommand command) throws RestaurantNotFoundException;
}

