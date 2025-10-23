package kdg.be.prog6.order.domain;

import kdg.be.prog6.common.Address;

import java.time.Instant;
import java.util.Objects;


public class Order {

    private final OrderId orderId;
    private final Address deliveryAddress;

    private OrderStatus status;

    private final Instant createdAt;
    private Instant updatedAt;

    private Order(OrderId orderId, Address deliveryAddress, OrderStatus status, Instant createdAt, Instant updatedAt) {
        this.orderId = Objects.requireNonNull(orderId, "orderId");
        this.deliveryAddress = Objects.requireNonNull(deliveryAddress, "deliveryAddress");
        this.status = Objects.requireNonNull(status, "status");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt");
    }

    public static Order create(Address deliveryAddress) {
        Instant now = Instant.now();
        return new Order(OrderId.create(), deliveryAddress, OrderStatus.PENDING, now, now);
    }

    private void transitionTo(OrderStatus expectedCurrent, OrderStatus next) {
        if (this.status != expectedCurrent) {
            throw new IllegalStateException("Invalid transition: " + this.status + " -> " + next);
        }
        this.status = next;
        this.updatedAt = Instant.now();
    }

    public void accept() { transitionTo(OrderStatus.PENDING, OrderStatus.ACCEPTED); }

    public void markReady() { transitionTo(OrderStatus.ACCEPTED, OrderStatus.READY); }

    public void dispatch() { transitionTo(OrderStatus.READY, OrderStatus.IN_TRANSIT); }

    public void deliver() { transitionTo(OrderStatus.IN_TRANSIT, OrderStatus.DELIVERED); }

    public OrderId getOrderId() { return orderId; }
    public Address getDeliveryAddress() { return deliveryAddress; }
    public OrderStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    @Override
    public String toString() {
        return "Order{" +
                "orderId=" + orderId +
                ", deliveryAddress=" + deliveryAddress +
                ", status=" + status +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
