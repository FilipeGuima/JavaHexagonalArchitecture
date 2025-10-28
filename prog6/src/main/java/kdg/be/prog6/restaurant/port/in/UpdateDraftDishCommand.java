package kdg.be.prog6.restaurant.port.in;

import kdg.be.prog6.restaurant.domain.FoodTag;
import kdg.be.prog6.restaurant.domain.Type;
import org.springframework.util.Assert;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record UpdateDraftDishCommand(
        UUID restaurantId,
        UUID dishId,
        String name,
        Type type,
        List<FoodTag> foodTags,
        String description,
        BigDecimal price,
        String picture
) {
    public UpdateDraftDishCommand {
        Assert.notNull(restaurantId, "restaurantId is required");
        Assert.notNull(dishId, "dishId is required");
        Assert.hasText(name, "name must not be blank");
        Assert.notNull(type, "type is required");
        Assert.notNull(price, "price is required");
        Assert.isTrue(price.signum() >= 0, "price must be >= 0");
    }
}