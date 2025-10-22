package kdg.be.prog6.restaurant.port.in;

import java.util.UUID;

public record SetRestaurantOpenCommand(UUID restaurantId, boolean open) {
}

