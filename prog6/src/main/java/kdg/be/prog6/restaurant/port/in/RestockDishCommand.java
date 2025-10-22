package kdg.be.prog6.restaurant.port.in;

import java.util.UUID;

public record RestockDishCommand(
        UUID restaurantId,
        UUID dishId
) {
}
