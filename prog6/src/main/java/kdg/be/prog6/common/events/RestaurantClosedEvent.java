package kdg.be.prog6.common.events;

import java.time.LocalDateTime;
import java.util.UUID;

public record RestaurantClosedEvent(
        LocalDateTime eventPit,
        UUID restaurantId
) implements DomainEvent {

    public RestaurantClosedEvent(UUID restaurantId) {
        this(LocalDateTime.now(), restaurantId);
    }
}
