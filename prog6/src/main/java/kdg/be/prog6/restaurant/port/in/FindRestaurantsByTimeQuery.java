package kdg.be.prog6.restaurant.port.in;

import kdg.be.prog6.restaurant.adapter.in.response.RestaurantDto;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

public interface FindRestaurantsByTimeQuery {
    List<RestaurantDto> findOpenRestaurants(DayOfWeek day, LocalTime time);
}