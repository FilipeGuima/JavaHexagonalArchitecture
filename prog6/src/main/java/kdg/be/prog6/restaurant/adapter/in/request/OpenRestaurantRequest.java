package kdg.be.prog6.restaurant.adapter.in.request;

import java.util.Map;

public record OpenRestaurantRequest(
        String name,
        String fullAddress,
        String contactEmail,
        String pictureUrls,
        long defaultPreparationTimeInMinutes,
        String cuisine,
        Map<String, TimeRangeDto> openingHours
) {
}