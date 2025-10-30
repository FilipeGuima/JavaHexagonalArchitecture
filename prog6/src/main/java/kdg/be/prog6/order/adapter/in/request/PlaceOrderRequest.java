package kdg.be.prog6.order.adapter.in.request;

import java.util.List;
import java.util.UUID;

public record PlaceOrderRequest(
        UUID restaurantId,
        String customerName,
        String customerEmail,
        String deliveryStreet,
        String deliveryHouseNumber,
        String deliveryPostalCode,
        String deliveryCity,
        String deliveryCountry,
        Double deliveryLat,
        Double deliveryLng,
        List<OrderItemDto> basket
) {}
