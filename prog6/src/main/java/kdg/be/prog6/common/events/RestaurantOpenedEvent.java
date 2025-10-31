package kdg.be.prog6.common.events;

import kdg.be.prog6.common.events.payload.AddressPayload;
import kdg.be.prog6.common.events.payload.CoordinatesPayload;
import kdg.be.prog6.common.events.payload.TimeRangePayload;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

public record RestaurantOpenedEvent(
        LocalDateTime occurredAt,
        UUID ownerId,
        UUID restaurantId,
        String restaurantName,
        AddressPayload address,
        CoordinatesPayload coordinates,
        Map<DayOfWeek, TimeRangePayload> openingHours,
        Duration defaultPreparationTime
) implements DomainEvent {

    public RestaurantOpenedEvent(UUID ownerId, UUID restaurantId, String restaurantName, AddressPayload address, CoordinatesPayload coordinates, Map<DayOfWeek, TimeRangePayload> openingHours, Duration defaultPreparationTime) {
        this(LocalDateTime.now(), ownerId, restaurantId, restaurantName, address, coordinates, openingHours, defaultPreparationTime);
    }

}