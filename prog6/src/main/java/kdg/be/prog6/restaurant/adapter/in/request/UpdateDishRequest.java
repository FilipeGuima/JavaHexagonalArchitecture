package kdg.be.prog6.restaurant.adapter.in.request;

import kdg.be.prog6.restaurant.domain.FoodTag;
import kdg.be.prog6.restaurant.domain.Type;

import java.math.BigDecimal;
import java.util.List;

public record UpdateDishRequest(
        String name,
        Type type,
        List<FoodTag> foodTags,
        String description,
        BigDecimal price,
        String picture
) {
}
