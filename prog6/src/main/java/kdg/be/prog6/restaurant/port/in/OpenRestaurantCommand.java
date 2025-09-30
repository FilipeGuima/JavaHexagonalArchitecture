package kdg.be.prog6.restaurant.port.in;

import kdg.be.prog6.restaurant.domain.Cuisine;

import java.util.Map;
import java.util.UUID;

public record OpenRestaurantCommand(
        UUID ownerId,
        String name,
        String fullAddress,
        String contactEmail,
        String pictureUrls,
//TODO
//        Duration defaultPreparationTime,
        Cuisine cuisine,
        Map<String, String> openingHours
) {}
