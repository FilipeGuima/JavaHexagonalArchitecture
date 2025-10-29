package kdg.be.prog6.common.events;

import kdg.be.prog6.common.events.payload.AddressPayload;
import kdg.be.prog6.common.events.payload.CoordinatesPayload;

import java.time.LocalDateTime;
import java.util.UUID;

public record OrderPlacedEvent(
        LocalDateTime occurredAt,
        UUID orderId,
        UUID restaurantId,
        AddressPayload dropoffAddress,
        CoordinatesPayload dropoffCoordinates
) implements DomainEvent {

    public OrderPlacedEvent(UUID orderId, UUID restaurantId, AddressPayload dropoffAddress, CoordinatesPayload dropoffCoordinates) {
        this(LocalDateTime.now(), orderId, restaurantId, dropoffAddress, dropoffCoordinates);
    }
}
