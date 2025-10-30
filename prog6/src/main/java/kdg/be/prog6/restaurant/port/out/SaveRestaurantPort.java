package kdg.be.prog6.restaurant.port.out;

import kdg.be.prog6.restaurant.domain.Restaurant;


public interface SaveRestaurantPort {
    Restaurant update(Restaurant restaurant);
}

