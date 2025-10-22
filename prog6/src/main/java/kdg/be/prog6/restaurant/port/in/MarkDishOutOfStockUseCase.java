package kdg.be.prog6.restaurant.port.in;

import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;

public interface MarkDishOutOfStockUseCase {
    Restaurant markOutOfStock(MarkDishOutOfStockCommand command) throws RestaurantNotFoundException;
}

