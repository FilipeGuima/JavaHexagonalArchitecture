package kdg.be.prog6.common.events;

import com.fasterxml.jackson.annotation.JsonFormat;
import kdg.be.prog6.common.events.payload.AddressPayload;
import kdg.be.prog6.common.events.payload.CoordinatesPayload;
import org.springframework.modulith.events.Externalized;

import java.time.LocalDateTime;
import java.util.UUID;

@Externalized("kdg.events::#{'restaurant.' + #this.restaurantId() + '.order.accepted.v1'}")
public record OrderAcceptedEvent(
        UUID eventId,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime occurredAt,
        UUID restaurantId,
        UUID orderId,
        AddressPayload pickupAddress,
        CoordinatesPayload pickupCoordinates,
        AddressPayload dropoffAddress,
        CoordinatesPayload dropoffCoordinates
) implements DomainEvent {

    public OrderAcceptedEvent(UUID orderId,
                              UUID restaurantId,
                              AddressPayload pickupAddress,
                              CoordinatesPayload pickupCoordinates,
                              AddressPayload dropoffAddress,
                              CoordinatesPayload dropoffCoordinates) {
        this(
                UUID.randomUUID(),
                LocalDateTime.now(),
                restaurantId,
                orderId,
                pickupAddress,
                pickupCoordinates,
                dropoffAddress,
                dropoffCoordinates
        );
    }
}
