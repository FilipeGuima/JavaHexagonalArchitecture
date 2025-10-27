package kdg.be.prog6.common.events;

import java.time.LocalDateTime;
import java.util.UUID;

public record OrderInTransitEvent(
        LocalDateTime occurredAt,
        UUID orderId
) implements DomainEvent {

    public OrderInTransitEvent(UUID orderId) {
        this(LocalDateTime.now(), orderId);
    }
}
