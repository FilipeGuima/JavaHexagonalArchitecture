package kdg.be.prog6.common.events;

import java.time.LocalDateTime;
import java.util.UUID;

public record RestaurantReopenedEvent(
        LocalDateTime occurredAt,
        UUID restaurantId
) implements DomainEvent {

    public RestaurantReopenedEvent(UUID restaurantId) {
        this(LocalDateTime.now(), restaurantId);
    }
}
