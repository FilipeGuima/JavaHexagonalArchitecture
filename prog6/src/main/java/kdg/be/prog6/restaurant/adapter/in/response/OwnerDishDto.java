package kdg.be.prog6.restaurant.adapter.in.response;

import kdg.be.prog6.restaurant.domain.DishStatus;
import kdg.be.prog6.restaurant.domain.FoodTag;
import kdg.be.prog6.restaurant.domain.Type;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record OwnerDishDto(
        UUID dishId,
        String dishName,
        Type type,
        List<FoodTag> foodTags,
        String description,
        BigDecimal price,
        String picture,
        DishStatus status
) {}