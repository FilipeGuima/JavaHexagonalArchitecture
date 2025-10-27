package kdg.be.prog6.common.events;

import java.time.LocalDateTime;
import java.util.UUID;

public record OrderRejectedEvent(
        LocalDateTime occurredAt,
        UUID orderId,
        String reason
) implements DomainEvent {

    public OrderRejectedEvent(UUID orderId, String reason) {
        this(LocalDateTime.now(), orderId, reason);
    }
}
