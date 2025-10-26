package kdg.be.prog6.order.adapter.out.messaging.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record OrderReadyMessage(
        UUID eventId,
        LocalDateTime occurredAt,
        UUID restaurantId,
        UUID orderId
) {}

