package kdg.be.prog6.order.domain;

import java.math.BigDecimal;
import java.util.UUID;

public class OrderItem {
    private final UUID dishId;
    private final String dishName;
    private final int quantity;
    private final BigDecimal priceAtPurchase;

    public OrderItem(UUID dishId, String dishName, int quantity, BigDecimal priceAtPurchase) {
        this.dishId = dishId;
        this.dishName = dishName;
        this.quantity = quantity;
        this.priceAtPurchase = priceAtPurchase;
    }

    public UUID getDishId() { return dishId; }
    public String getDishName() { return dishName; }
    public int getQuantity() { return quantity; }
    public BigDecimal getPriceAtPurchase() { return priceAtPurchase; }
}
