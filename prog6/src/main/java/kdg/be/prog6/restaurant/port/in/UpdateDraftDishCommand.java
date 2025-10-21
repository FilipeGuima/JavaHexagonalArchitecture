package kdg.be.prog6.restaurant.port.in;

import kdg.be.prog6.restaurant.domain.FoodTag;
import kdg.be.prog6.restaurant.domain.Type;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record UpdateDraftDishCommand(
        UUID restaurantId,
        UUID dishId,
        String name,
        Type type,
        List<FoodTag> foodTags, // changed from single FoodTag
        String description,
        BigDecimal price,
        String picture
) {
}