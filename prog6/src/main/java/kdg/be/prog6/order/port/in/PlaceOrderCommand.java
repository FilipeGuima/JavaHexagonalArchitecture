package kdg.be.prog6.order.port.in;

import kdg.be.prog6.common.Address;
import kdg.be.prog6.common.Coordinates;

import java.util.List;
import java.util.UUID;

public record PlaceOrderCommand(
        UUID restaurantId,
        Address pickupAddress,
        Coordinates pickupCoordinates,
        Address dropoffAddress,
        Coordinates dropoffCoordinates,
        List<BasketItem> basket
) {
    public record BasketItem(UUID dishId, int quantity) {}
}
