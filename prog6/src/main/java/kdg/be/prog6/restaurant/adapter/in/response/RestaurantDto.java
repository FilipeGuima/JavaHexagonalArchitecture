package kdg.be.prog6.restaurant.adapter.in.response;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import kdg.be.prog6.common.configuration.DurationSerializer;
import kdg.be.prog6.restaurant.domain.Cuisine;
import kdg.be.prog6.restaurant.domain.TimeRange;

import java.time.DayOfWeek;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;

public record RestaurantDto(
        UUID restaurantId,
        String name,
        String address,
        String url,
        @JsonSerialize(using = DurationSerializer.class)
        Duration defaultPreparationTime,
        Cuisine cuisine,
        Map<DayOfWeek, TimeRange> openingHours
) {
}