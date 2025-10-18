package kdg.be.prog6.restaurant.adapter.in.request;

import kdg.be.prog6.restaurant.domain.Cuisine;
import kdg.be.prog6.restaurant.domain.TimeRange;

import java.time.DayOfWeek;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;

public record OpenRestaurantRequest(
        UUID ownerId,
        String name,
        String fullAddress,
        String contactEmail,
        String pictureUrls,
        long defaultPreparationTimeInMinutes,
        Cuisine cuisine,
        Map<DayOfWeek, TimeRange> openingHours
) {
}