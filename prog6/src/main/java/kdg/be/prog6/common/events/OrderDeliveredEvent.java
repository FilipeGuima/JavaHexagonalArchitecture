package kdg.be.prog6.common.events;

import java.time.LocalDateTime;
import java.util.UUID;

public record OrderDeliveredEvent(
        LocalDateTime occurredAt,
        UUID orderId
) implements DomainEvent {

    public OrderDeliveredEvent(UUID orderId) {
        this(LocalDateTime.now(), orderId);
    }
}
