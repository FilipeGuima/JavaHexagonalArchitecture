package kdg.be.prog6.common.events;

import kdg.be.prog6.common.Address;
import kdg.be.prog6.common.Coordinates;

import java.time.LocalDateTime;
import java.util.UUID;

public record OrderPlacedEvent(
        LocalDateTime occurredAt,
        UUID orderId,
        UUID restaurantId,
        Address dropoffAddress,
        Coordinates dropoffCoordinates
) implements DomainEvent {

    public OrderPlacedEvent(UUID orderId, UUID restaurantId, Address dropoffAddress, Coordinates dropoffCoordinates) {
        this(LocalDateTime.now(), orderId, restaurantId, dropoffAddress, dropoffCoordinates);
    }
}
