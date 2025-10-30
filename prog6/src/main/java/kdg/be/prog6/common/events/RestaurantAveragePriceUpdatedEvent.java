package kdg.be.prog6.common.events;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

public record RestaurantAveragePriceUpdatedEvent(
        LocalDateTime occurredAt,
        UUID restaurantId,
        Instant effectiveAt,
        BigDecimal newAveragePrice
) implements DomainEvent {
    public RestaurantAveragePriceUpdatedEvent(UUID restaurantId, Instant effectiveAt, BigDecimal newAveragePrice) {
        this(LocalDateTime.now(), restaurantId, effectiveAt, newAveragePrice);
    }
}

