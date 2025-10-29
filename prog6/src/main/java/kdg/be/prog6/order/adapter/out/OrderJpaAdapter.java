package kdg.be.prog6.order.adapter.out;

import kdg.be.prog6.common.Address;
import kdg.be.prog6.common.Coordinates;
import kdg.be.prog6.order.domain.Order;
import kdg.be.prog6.order.domain.OrderId;
import kdg.be.prog6.order.domain.OrderStatus;
import kdg.be.prog6.order.port.out.LoadOrderPort;
import kdg.be.prog6.order.port.out.UpdateOrderPort;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class OrderJpaAdapter implements LoadOrderPort, UpdateOrderPort {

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
    public Order update(Order order) {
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
        Order domain = new Order(
                new OrderId(entity.getId()),
                entity.getRestaurantId(),
                pickup,
                pickupCoords,
                dropoff,
                dropoffCoords,
                OrderStatus.valueOf(entity.getStatus()),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
        if (entity.getCourierLat() != null && entity.getCourierLng() != null) {
            domain.updateCourierLocation(new Coordinates(entity.getCourierLat(), entity.getCourierLng()));
        }
        return domain;
    }

    private OrderJpaEntity mapToOrderJpaEntity(Order order) {
        OrderJpaEntity entity = new OrderJpaEntity(
                order.getOrderId().uuid(),
                order.getRestaurantId(),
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
                order.getStatus().name(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
        if (order.getCourierLocation() != null) {
            entity.setCourierLat(order.getCourierLocation().latitude());
            entity.setCourierLng(order.getCourierLocation().longitude());
        }
        return entity;
    }
}
