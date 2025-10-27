package kdg.be.prog6.order.adapter.in.request;

import kdg.be.prog6.common.Address;
import kdg.be.prog6.common.Coordinates;

import java.util.List;
import java.util.UUID;

public record PlaceOrderRequest(
        UUID restaurantId,
        Address pickupAddress,
        Coordinates pickupCoordinates,
        Address dropoffAddress,
        Coordinates dropoffCoordinates,
        List<OrderItemDto> basket
) {}

