package kdg.be.prog6.restaurant.port.out;

import kdg.be.prog6.restaurant.domain.Restaurant;
import java.util.List;

public interface LoadRestaurantPort {
    List<Restaurant> loadAllRestaurants();
}