package kdg.be.prog6.restaurant.port.in;

import kdg.be.prog6.restaurant.domain.FoodTag;
import kdg.be.prog6.restaurant.domain.Type;
import java.math.BigDecimal;
import java.util.UUID;

public record UpdateDraftDishCommand(
        UUID restaurantId,
        UUID dishId,
        String name,
        Type type,
        FoodTag foodTag, // TODO: Change to List<FoodTag>
        String description,
        BigDecimal price,
        String picture
) {
}