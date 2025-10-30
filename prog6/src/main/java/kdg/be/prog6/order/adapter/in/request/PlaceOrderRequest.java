package kdg.be.prog6.order.adapter.in.request;

import java.util.List;
import java.util.UUID;

public record PlaceOrderRequest(
        UUID restaurantId,
        String customerName,
        String customerEmail,
        String dropoffStreet,
        String dropoffHouseNumber,
        String dropoffPostalCode,
        String dropoffCity,
        String dropoffCountry,
        Double dropoffLat,
        Double dropoffLng,
        List<OrderItemDto> basket
) {}
