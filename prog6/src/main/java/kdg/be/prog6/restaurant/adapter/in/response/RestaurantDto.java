package kdg.be.prog6.restaurant.adapter.in.response;

import kdg.be.prog6.restaurant.domain.Cuisine;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;

public record RestaurantDto(
        UUID restaurantId,
        String name,
        String address,
        String url,
        Duration defaultPreparationTime,
        Cuisine cuisine,
        Map<String, String> openingHours
) {
}