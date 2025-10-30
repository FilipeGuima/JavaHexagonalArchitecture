package kdg.be.prog6.order.port.in;

import kdg.be.prog6.common.Address;
import kdg.be.prog6.common.Coordinates;
import org.springframework.util.Assert;

import java.util.List;
import java.util.UUID;

import kdg.be.prog6.order.domain.exceptions.InvalidBasketException;

public record PlaceOrderCommand(
        UUID restaurantId,
        String customerName,
        String customerEmail,
        Address deliveryAddress,
        Coordinates deliveryCoordinates,
        List<BasketItem> basket
) {
    public PlaceOrderCommand {
        Assert.notNull(restaurantId, "restaurantId is required");
        Assert.hasText(customerName, "customerName is required");
        Assert.hasText(customerEmail, "customerEmail is required");
        Assert.notNull(deliveryAddress, "deliveryAddress is required");
        Assert.notNull(deliveryCoordinates, "deliveryCoordinates is required");
        if (basket == null || basket.isEmpty()) {
            throw new InvalidBasketException("Basket must contain at least one item");
        }
        basket.forEach(item -> {
            Assert.notNull(item, "basket item must not be null");
            Assert.notNull(item.dishId(), "basket item dishId is required");
            Assert.isTrue(item.quantity() > 0, "basket item quantity must be > 0");
        });
    }

    public record BasketItem(UUID dishId, int quantity) {}
}
