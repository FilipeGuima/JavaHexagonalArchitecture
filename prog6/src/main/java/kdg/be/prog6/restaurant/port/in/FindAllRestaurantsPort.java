package kdg.be.prog6.restaurant.port.in;

import kdg.be.prog6.restaurant.domain.Restaurant;
import java.util.List;

public interface FindAllRestaurantsPort {
    List<Restaurant> findAll();
}