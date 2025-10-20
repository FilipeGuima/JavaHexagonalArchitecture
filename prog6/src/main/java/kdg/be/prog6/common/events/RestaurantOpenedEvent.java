package kdg.be.prog6.common.events;

import kdg.be.prog6.restaurant.domain.TimeRange;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

public record RestaurantOpenedEvent(
        LocalDateTime eventPit,
        UUID ownerId,
        UUID restaurantId,
        String restaurantName,
        Map<DayOfWeek, TimeRange> openingHours
) implements DomainEvent {

    public RestaurantOpenedEvent(UUID ownerId, UUID restaurantId, String restaurantName, Map<DayOfWeek, TimeRange> openingHours) {
        this(LocalDateTime.now(), ownerId, restaurantId, restaurantName, openingHours); // <-- ADD TO CONSTRUCTOR
    }

    @Override
    public LocalDateTime eventPit() {
        return eventPit;
    }
}