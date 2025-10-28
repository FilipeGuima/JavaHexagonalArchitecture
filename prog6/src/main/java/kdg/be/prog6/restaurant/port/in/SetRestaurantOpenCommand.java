package kdg.be.prog6.restaurant.port.in;

import org.springframework.util.Assert;
import java.util.UUID;

public record SetRestaurantOpenCommand(UUID restaurantId, boolean open) {
    public SetRestaurantOpenCommand {
        Assert.notNull(restaurantId, "restaurantId is required");
    }
}
