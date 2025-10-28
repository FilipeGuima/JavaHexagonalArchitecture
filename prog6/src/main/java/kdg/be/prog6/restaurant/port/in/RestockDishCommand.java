package kdg.be.prog6.restaurant.port.in;

import org.springframework.util.Assert;

import java.util.UUID;

public record RestockDishCommand(
        UUID restaurantId,
        UUID dishId
) {
    public RestockDishCommand {
        Assert.notNull(restaurantId, "restaurantId is required");
        Assert.notNull(dishId, "dishId is required");
    }
}
