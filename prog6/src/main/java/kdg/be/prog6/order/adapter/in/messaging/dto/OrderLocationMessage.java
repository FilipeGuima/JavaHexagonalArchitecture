package kdg.be.prog6.order.adapter.in.messaging.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OrderLocationMessage(
        UUID eventId,
        LocalDateTime occurredAt,
        UUID restaurantId,
        UUID orderId,
        LocationDto location
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record LocationDto(double lat, double lng) {}
}
