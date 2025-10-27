package kdg.be.prog6.common.events;

import java.time.LocalDateTime;
import java.util.UUID;

public record DishBecameUnavailableEvent(
        LocalDateTime occurredAt,
        UUID restaurantId,
        UUID dishId,
        String dishName
) implements DomainEvent {

    public DishBecameUnavailableEvent(UUID restaurantId, UUID dishId, String dishName) {
        this(LocalDateTime.now(), restaurantId, dishId, dishName);
    }
}

