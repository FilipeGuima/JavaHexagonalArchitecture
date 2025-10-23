package kdg.be.prog6.common.events;

import kdg.be.prog6.common.Address;
import kdg.be.prog6.common.Coordinates;

import java.time.LocalDateTime;
import java.util.UUID;

public record OrderAcceptedEvent(
        LocalDateTime eventPit,
        UUID orderId,
        UUID restaurantId,
        Address pickupAddress,
        Coordinates pickupCoordinates,
        Address dropoffAddress,
        Coordinates dropoffCoordinates
) implements DomainEvent {

    public OrderAcceptedEvent(UUID orderId,
                              UUID restaurantId,
                              Address pickupAddress,
                              Coordinates pickupCoordinates,
                              Address dropoffAddress,
                              Coordinates dropoffCoordinates) {
        this(LocalDateTime.now(), orderId, restaurantId, pickupAddress, pickupCoordinates, dropoffAddress, dropoffCoordinates);
    }
}

