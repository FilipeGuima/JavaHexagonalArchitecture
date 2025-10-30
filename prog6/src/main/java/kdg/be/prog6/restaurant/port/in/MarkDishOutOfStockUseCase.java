package kdg.be.prog6.restaurant.port.in;

import kdg.be.prog6.restaurant.adapter.in.response.RestaurantDto;
import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;

public interface MarkDishOutOfStockUseCase {
    RestaurantDto markOutOfStock(MarkDishOutOfStockCommand command) throws RestaurantNotFoundException;
}
