package kdg.be.prog6.common.events;

import java.time.LocalDateTime;
import java.util.UUID;

public record DishBackInStockEvent(
        LocalDateTime eventPit,
        UUID restaurantId,
        UUID dishId,
        String dishName
) implements DomainEvent {

    public DishBackInStockEvent(UUID restaurantId, UUID dishId, String dishName) {
        this(LocalDateTime.now(), restaurantId, dishId, dishName);
    }
}

