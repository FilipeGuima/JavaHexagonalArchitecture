package kdg.be.prog6.order.adapter.out.messaging.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import kdg.be.prog6.common.Address;
import kdg.be.prog6.common.Coordinates;

import java.time.LocalDateTime;
import java.util.UUID;

public record OrderAcceptedMessage(
        UUID eventId,
        LocalDateTime occurredAt,
        UUID restaurantId,
        UUID orderId,
        AddressDto pickupAddress,
        CoordinatesDto pickupCoordinates,
        AddressDto dropoffAddress,
        CoordinatesDto dropoffCoordinates
) {
    public record AddressDto(
            @JsonProperty("street") String street,
            @JsonProperty("number") String number,
            @JsonProperty("postalCode") String postalCode,
            @JsonProperty("city") String city
    ) {
        public static AddressDto fromDomain(Address address) {
            return new AddressDto(
                    address.street(),
                    address.houseNumber(),
                    address.postalCode(),
                    address.city()
            );
        }
    }

    public record CoordinatesDto(
            @JsonProperty("lat") double lat,
            @JsonProperty("lng") double lng
    ) {
        public static CoordinatesDto fromDomain(Coordinates coordinates) {
            return new CoordinatesDto(coordinates.latitude(), coordinates.longitude());
        }
    }
}
