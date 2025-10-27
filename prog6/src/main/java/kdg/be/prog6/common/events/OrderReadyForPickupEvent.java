package kdg.be.prog6.common.events;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.modulith.events.Externalized;


@Externalized("kdg.events::#{'restaurant.' + #this.restaurantId() + '.order.ready.v1'}")
public record OrderReadyForPickupEvent(
        UUID eventId,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime occurredAt,
        UUID restaurantId,
        UUID orderId
) implements DomainEvent {

    public OrderReadyForPickupEvent(UUID orderId, UUID restaurantId) {
        // Pass parameters in the correct order: restaurantId, then orderId
        this(UUID.randomUUID(), LocalDateTime.now(), restaurantId, orderId);
    }
}
