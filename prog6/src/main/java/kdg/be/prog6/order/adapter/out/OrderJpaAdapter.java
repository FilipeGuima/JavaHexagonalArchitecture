package kdg.be.prog6.order.adapter.out;

import kdg.be.prog6.common.Address;
import kdg.be.prog6.common.Coordinates;
import kdg.be.prog6.order.domain.Order;
import kdg.be.prog6.order.domain.OrderId;
import kdg.be.prog6.order.domain.OrderStatus;
import kdg.be.prog6.order.port.out.LoadOrderPort;
import kdg.be.prog6.order.port.out.SaveOrderPort;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import kdg.be.prog6.order.domain.OrderItem;

@Repository
public class OrderJpaAdapter implements LoadOrderPort, SaveOrderPort {

    private final OrderJpaRepository repository;

    public OrderJpaAdapter(OrderJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Order> loadById(UUID orderId) {
        return repository.findById(orderId).map(this::mapToOrderDomainEntity);
    }

    @Override
    public List<Order> loadAllOrders() {
        return repository.findAll().stream().map(this::mapToOrderDomainEntity).collect(Collectors.toList());
    }

    @Override
    public List<Order> loadPendingOrdersOlderThan(Instant cutoff) {
        return repository.findPendingOlderThan(cutoff).stream().map(this::mapToOrderDomainEntity).collect(Collectors.toList());
    }

    @Override
    public long countAcceptedByRestaurant(UUID restaurantId) {
        return repository.countAcceptedByRestaurant(restaurantId);
    }

    @Override
    public Order save(Order order) {
        OrderJpaEntity entity = mapToOrderJpaEntity(order);
        repository.save(entity);
        return order;
    }

    private Order mapToOrderDomainEntity(OrderJpaEntity entity) {
        Address pickup = new Address(
                entity.getPickupStreet(), entity.getPickupHouseNumber(), entity.getPickupPostalCode(), entity.getPickupCity(), entity.getPickupCountry()
        );
        Coordinates pickupCoords = new Coordinates(entity.getPickupLat(), entity.getPickupLng());
        Address dropoff = new Address(
                entity.getDropoffStreet(), entity.getDropoffHouseNumber(), entity.getDropoffPostalCode(), entity.getDropoffCity(), entity.getDropoffCountry()
        );
        Coordinates dropoffCoords = new Coordinates(entity.getDropoffLat(), entity.getDropoffLng());
        java.util.List<OrderItem> items = entity.getItems() == null ? java.util.List.of() : entity.getItems().stream()
                .map(i -> new OrderItem(i.getDishId(), i.getDishName(), i.getQuantity(), i.getPriceAtPurchase()))
                .toList();

        Coordinates courierCoords = null;
        if (entity.getCourierLat() != null && entity.getCourierLng() != null) {
            courierCoords = new Coordinates(entity.getCourierLat(), entity.getCourierLng());
        }

        return new Order(
                new OrderId(entity.getId()),
                entity.getRestaurantId(),
                pickup,
                pickupCoords,
                dropoff,
                dropoffCoords,
                OrderStatus.valueOf(entity.getStatus()),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getCustomerName(),
                entity.getCustomerEmail(),
                items,
                entity.getRejectionReason(),
                courierCoords
        );
    }

    private OrderJpaEntity mapToOrderJpaEntity(Order order) {
        java.util.List<OrderItemEmbeddable> items = order.getItems() == null ? java.util.List.of() : order.getItems().stream()
                .map(i -> new OrderItemEmbeddable(i.getDishId(), i.getDishName(), i.getQuantity(), i.getPriceAtPurchase()))
                .toList();
        OrderJpaEntity entity = new OrderJpaEntity(
                order.getOrderId().uuid(),
                order.getRestaurantId(),
                order.getCustomerName(),
                order.getCustomerEmail(),
                order.getPickupAddress().street(),
                order.getPickupAddress().houseNumber(),
                order.getPickupAddress().postalCode(),
                order.getPickupAddress().city(),
                order.getPickupAddress().country(),
                order.getPickupCoordinates().latitude(),
                order.getPickupCoordinates().longitude(),
                order.getDeliveryAddress().street(),
                order.getDeliveryAddress().houseNumber(),
                order.getDeliveryAddress().postalCode(),
                order.getDeliveryAddress().city(),
                order.getDeliveryAddress().country(),
                order.getDeliveryCoordinates().latitude(),
                order.getDeliveryCoordinates().longitude(),
                items,
                order.getStatus().name(),
                order.getCreatedAt(),
                order.getUpdatedAt(),
                order.getRejectionReason()
        );
        if (order.getCourierLocation() != null) {
            entity.setCourierLat(order.getCourierLocation().latitude());
            entity.setCourierLng(order.getCourierLocation().longitude());
        }
        return entity;
    }
}
