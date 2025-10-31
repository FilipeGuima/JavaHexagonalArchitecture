package kdg.be.prog6.order.domain;

import kdg.be.prog6.common.Address;
import kdg.be.prog6.common.Coordinates;
import kdg.be.prog6.common.events.DomainEvent;
import kdg.be.prog6.common.events.OrderAcceptedEvent;
import kdg.be.prog6.common.events.OrderDeliveredEvent;
import kdg.be.prog6.common.events.OrderInTransitEvent;
import kdg.be.prog6.common.events.OrderPlacedEvent;
import kdg.be.prog6.common.events.OrderReadyForPickupEvent;
import kdg.be.prog6.common.events.OrderRejectedEvent;
import kdg.be.prog6.common.events.payload.AddressPayload;
import kdg.be.prog6.common.events.payload.CoordinatesPayload;
import kdg.be.prog6.order.domain.exceptions.InvalidOrderStatusTransitionException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;


public class Order {

    private final OrderId orderId;
    private final UUID restaurantId;
    private final Address pickupAddress;
    private final Coordinates pickupCoordinates;
    private final Address deliveryAddress;
    private final Coordinates deliveryCoordinates;

    private OrderStatus status;

    private final Instant createdAt;
    private Instant updatedAt;

    private final List<DomainEvent> domainEvents = new ArrayList<>();

    private Coordinates courierLocation;

    private final String customerName;
    private final String customerEmail;
    private final List<OrderItem> items;
    private String rejectionReason;

    public Order(OrderId orderId,
                 UUID restaurantId,
                 Address pickupAddress,
                 Coordinates pickupCoordinates,
                 Address deliveryAddress,
                 Coordinates deliveryCoordinates,
                 OrderStatus status,
                 Instant createdAt,
                 Instant updatedAt,
                 String customerName,
                 String customerEmail,
                 List<OrderItem> items,
                 String rejectionReason,
                 Coordinates courierLocation) {
        this.orderId = Objects.requireNonNull(orderId, "orderId");
        this.restaurantId = Objects.requireNonNull(restaurantId, "restaurantId");
        this.pickupAddress = Objects.requireNonNull(pickupAddress, "pickupAddress");
        this.pickupCoordinates = Objects.requireNonNull(pickupCoordinates, "pickupCoordinates");
        this.deliveryAddress = Objects.requireNonNull(deliveryAddress, "deliveryAddress");
        this.deliveryCoordinates = Objects.requireNonNull(deliveryCoordinates, "deliveryCoordinates");
        this.status = Objects.requireNonNull(status, "status");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt");
        this.customerName = Objects.requireNonNull(customerName, "customerName");
        this.customerEmail = Objects.requireNonNull(customerEmail, "customerEmail");
        this.items = items == null ? List.of() : List.copyOf(items);
        this.rejectionReason = rejectionReason;
        this.courierLocation = courierLocation;
    }

    public Order(OrderId orderId,
                 UUID restaurantId,
                 Address pickupAddress,
                 Coordinates pickupCoordinates,
                 Address deliveryAddress,
                 Coordinates deliveryCoordinates,
                 OrderStatus status,
                 Instant createdAt,
                 Instant updatedAt,
                 String customerName,
                 String customerEmail,
                 List<OrderItem> items,
                 String rejectionReason) {
        this(orderId, restaurantId, pickupAddress, pickupCoordinates, deliveryAddress, deliveryCoordinates, status,
                createdAt, updatedAt, customerName, customerEmail, items, rejectionReason, null);
    }

    public static Order create(UUID restaurantId,
                               Address pickupAddress,
                               Coordinates pickupCoordinates,
                               Address deliveryAddress,
                               Coordinates deliveryCoordinates,
                               String customerName,
                               String customerEmail,
                               List<OrderItem> items) {
        Instant now = Instant.now();
        Order order = new Order(OrderId.create(), restaurantId, pickupAddress, pickupCoordinates, deliveryAddress, deliveryCoordinates, OrderStatus.PENDING, now, now, customerName, customerEmail, items, null);

        order.domainEvents.add(new OrderPlacedEvent(
                order.orderId.uuid(),
                order.restaurantId,
                AddressPayload.fromDomain(order.deliveryAddress),
                CoordinatesPayload.fromDomain(order.deliveryCoordinates)
        ));

        return order;
    }

    private void transitionTo(OrderStatus expectedCurrent, OrderStatus next) {
        if (this.status != expectedCurrent) {
            throw new InvalidOrderStatusTransitionException("Invalid transition: " + this.status + " -> " + next);
        }
        this.status = next;
        this.updatedAt = Instant.now();
    }

    public void accept() {
        transitionTo(OrderStatus.PENDING, OrderStatus.ACCEPTED);
        this.domainEvents.add(new OrderAcceptedEvent(
                this.orderId.uuid(),
                this.restaurantId,
                AddressPayload.fromDomain(this.pickupAddress),
                CoordinatesPayload.fromDomain(this.pickupCoordinates),
                AddressPayload.fromDomain(this.deliveryAddress),
                CoordinatesPayload.fromDomain(this.deliveryCoordinates)
        ));
    }

    public void markReadyForPickup() {
        transitionTo(OrderStatus.ACCEPTED, OrderStatus.READY);
        this.domainEvents.add(new OrderReadyForPickupEvent(
                this.orderId.uuid(),
                this.restaurantId
        ));
    }

    public void markPickedUp() {
        transitionTo(OrderStatus.READY, OrderStatus.IN_TRANSIT);
        this.domainEvents.add(new OrderInTransitEvent(
                this.orderId.uuid()
        ));
    }

    public void markDelivered() {
        transitionTo(OrderStatus.IN_TRANSIT, OrderStatus.DELIVERED);
        this.domainEvents.add(new OrderDeliveredEvent(
                this.orderId.uuid()
        ));
    }

    public void reject(String reason) {
        transitionTo(OrderStatus.PENDING, OrderStatus.REJECTED);
        this.rejectionReason = reason;
        this.domainEvents.add(new OrderRejectedEvent(
                this.orderId.uuid(),
                reason
        ));
    }

    public void updateCourierLocation(Coordinates newLocation) {
        this.courierLocation = Objects.requireNonNull(newLocation, "courierLocation");
        this.updatedAt = Instant.now();
    }

    public OrderId getOrderId() { return orderId; }
    public UUID getRestaurantId() { return restaurantId; }
    public Address getPickupAddress() { return pickupAddress; }
    public Coordinates getPickupCoordinates() { return pickupCoordinates; }
    public Address getDeliveryAddress() { return deliveryAddress; }
    public Coordinates getDeliveryCoordinates() { return deliveryCoordinates; }
    public OrderStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public List<DomainEvent> getDomainEvents() { return domainEvents; }
    public Coordinates getCourierLocation() { return courierLocation; }
    public String getCustomerName() { return customerName; }
    public String getCustomerEmail() { return customerEmail; }
    public List<OrderItem> getItems() { return items; }
    public String getRejectionReason() { return rejectionReason; }

    @Override
    public String toString() {
        return "Order{" +
                "orderId=" + orderId +
                ", restaurantId=" + restaurantId +
                ", pickupAddress=" + pickupAddress +
                ", pickupCoordinates=" + pickupCoordinates +
                ", deliveryAddress=" + deliveryAddress +
                ", deliveryCoordinates=" + deliveryCoordinates +
                ", status=" + status +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
