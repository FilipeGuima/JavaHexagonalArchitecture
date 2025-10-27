package kdg.be.prog6.common.events;

import java.time.LocalDateTime;
import java.util.UUID;

public record RestaurantClosedEvent(
        LocalDateTime occurredAt,
        UUID restaurantId
) implements DomainEvent {

    public RestaurantClosedEvent(UUID restaurantId) {
        this(LocalDateTime.now(), restaurantId);
    }
}
