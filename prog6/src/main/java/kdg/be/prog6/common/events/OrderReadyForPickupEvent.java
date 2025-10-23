package kdg.be.prog6.common.events;

import java.time.LocalDateTime;
import java.util.UUID;

public record OrderReadyForPickupEvent(
        LocalDateTime eventPit,
        UUID orderId,
        UUID restaurantId
) implements DomainEvent {

    public OrderReadyForPickupEvent(UUID orderId, UUID restaurantId) {
        this(LocalDateTime.now(), orderId, restaurantId);
    }
}

