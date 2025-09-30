package kdg.be.prog6.common.events;


import kdg.be.prog6.restaurant.domain.Restaurant;

import java.time.LocalDateTime;
import java.util.UUID;

public record RestaurantOpenedEvent(LocalDateTime eventPit, UUID ownerId, UUID restaurantId, String restaurantName) implements DomainEvent {

    public RestaurantOpenedEvent(UUID ownerId, UUID restaurantId, String restaurantName) {
        this(LocalDateTime.now(), ownerId, restaurantId, restaurantName);
    }

    @Override
    public LocalDateTime eventPit() {
        return eventPit();
    }
}