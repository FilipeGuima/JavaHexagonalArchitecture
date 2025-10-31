package kdg.be.prog6.restaurant.adapter.in.response;

import kdg.be.prog6.common.Address;
import kdg.be.prog6.common.Coordinates;
import kdg.be.prog6.restaurant.domain.Cuisine;
import kdg.be.prog6.restaurant.domain.TimeRange;

import java.time.DayOfWeek;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record OwnerRestaurantDto(
        UUID restaurantId,
        String name,
        Address address,
        Coordinates coordinates,
        String url,
        Duration defaultPreparationTime,
        Cuisine cuisine,
        Map<DayOfWeek, TimeRange> openingHours,
        boolean open,
        List<OwnerDishDto> menu
) {}