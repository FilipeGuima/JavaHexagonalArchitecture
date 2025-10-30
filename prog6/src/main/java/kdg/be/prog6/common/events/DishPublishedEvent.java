package kdg.be.prog6.common.events;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record DishPublishedEvent(
        LocalDateTime occurredAt,
        UUID restaurantId,
        UUID dishId,
        String dishName,
        BigDecimal price
) implements DomainEvent {

    public DishPublishedEvent(UUID restaurantId, UUID dishId, String dishName, BigDecimal price) {
        this(LocalDateTime.now(), restaurantId, dishId, dishName, price);
    }
}

