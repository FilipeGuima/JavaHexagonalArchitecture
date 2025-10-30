package kdg.be.prog6.restaurant.port.in;

import kdg.be.prog6.restaurant.domain.Cuisine;
import kdg.be.prog6.restaurant.adapter.in.response.RestaurantDto;

import java.util.List;
import java.util.Optional;

public interface FindRestaurantsQuery {
    record Criteria(
            Optional<Cuisine> cuisine,
            Optional<String> priceRange,
            Optional<Double> maxDistanceKm,
            Optional<Integer> maxEstimatedMinutes,
            Optional<Double> originLat,
            Optional<Double> originLng
    ) {}

    List<RestaurantDto> find(Criteria criteria);
}
