package kdg.be.prog6.order.port.in;

import kdg.be.prog6.common.Address;
import kdg.be.prog6.common.Coordinates;
import org.springframework.util.Assert;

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
    public PlaceOrderCommand {
        Assert.notNull(restaurantId, "restaurantId is required");
        Assert.notNull(pickupAddress, "pickupAddress is required");
        Assert.notNull(pickupCoordinates, "pickupCoordinates is required");
        Assert.notNull(dropoffAddress, "dropoffAddress is required");
        Assert.notNull(dropoffCoordinates, "dropoffCoordinates is required");
        if (basket != null) {
            basket.forEach(item -> {
                Assert.notNull(item, "basket item must not be null");
                Assert.notNull(item.dishId(), "basket item dishId is required");
                Assert.isTrue(item.quantity() > 0, "basket item quantity must be > 0");
            });
        }
    }

    public record BasketItem(UUID dishId, int quantity) {}
}
