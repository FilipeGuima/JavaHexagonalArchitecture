package kdg.be.prog6.restaurant.port.in;

import kdg.be.prog6.restaurant.adapter.in.response.RestaurantDto;
import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;
import kdg.be.prog6.restaurant.domain.exceptions.TooManyPublishedDishesException;

public interface PublishDishUseCase {
    RestaurantDto publishDish(PublishDishCommand command)
            throws RestaurantNotFoundException, TooManyPublishedDishesException, IllegalStateException;
}