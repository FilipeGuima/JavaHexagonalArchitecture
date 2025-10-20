package kdg.be.prog6.restaurant.port.in;

import kdg.be.prog6.restaurant.domain.FoodTag;
import kdg.be.prog6.restaurant.domain.Type;

import java.math.BigDecimal;
import java.util.UUID;
//TODO: support a List<FoodTag>

public record AddDishToDraftsCommand(
        UUID restaurantId,
        String name,
        Type type,
        FoodTag foodTag, // TODO: Change to List<FoodTag>
        String description,
        BigDecimal price,
        String picture
) {
}