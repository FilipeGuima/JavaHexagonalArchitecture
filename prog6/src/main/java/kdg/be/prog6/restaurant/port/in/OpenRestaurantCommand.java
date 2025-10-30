package kdg.be.prog6.restaurant.port.in;

import kdg.be.prog6.common.Address;
import kdg.be.prog6.restaurant.domain.Cuisine;
import kdg.be.prog6.restaurant.domain.TimeRange;

import java.time.DayOfWeek;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;

public record OpenRestaurantCommand(
        UUID ownerId,
        String name,
        Address fullAddress,
        String contactEmail,
        String pictureUrls,
        Duration defaultPreparationTime,
        Cuisine cuisine,
        Map<DayOfWeek, TimeRange> openingHours
) {}