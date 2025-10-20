package kdg.be.prog6.restaurant.port.in;

import kdg.be.prog6.restaurant.domain.Restaurant;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

public interface FindRestaurantsByTimeQuery {
    List<Restaurant> findOpenRestaurants(DayOfWeek day, LocalTime time);
}