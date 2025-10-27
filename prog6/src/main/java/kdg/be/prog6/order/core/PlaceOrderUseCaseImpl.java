package kdg.be.prog6.order.core;

import kdg.be.prog6.order.adapter.out.DishAvailabilityProjectionJpaEntity;
import kdg.be.prog6.order.adapter.out.DishAvailabilityProjectionRepository;
import kdg.be.prog6.order.domain.Order;
import kdg.be.prog6.order.domain.exceptions.InvalidBasketException;
import kdg.be.prog6.order.port.in.PlaceOrderCommand;
import kdg.be.prog6.order.port.in.PlaceOrderUseCase;
import kdg.be.prog6.order.port.out.UpdateOrderPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PlaceOrderUseCaseImpl implements PlaceOrderUseCase {

    private final List<UpdateOrderPort> updateOrderPorts;
    private final DishAvailabilityProjectionRepository projectionRepository;

    public PlaceOrderUseCaseImpl(List<UpdateOrderPort> updateOrderPorts,
                                 DishAvailabilityProjectionRepository projectionRepository) {
        this.updateOrderPorts = updateOrderPorts;
        this.projectionRepository = projectionRepository;
    }

    @Override
    @Transactional
    public Order placeOrder(PlaceOrderCommand command) {
        List<UUID> dishIds = command.basket() == null ? List.of() :
                command.basket().stream().map(PlaceOrderCommand.BasketItem::dishId).toList();
        if (!dishIds.isEmpty()) {
            var rows = projectionRepository.findAllByRestaurantIdAndDishIds(command.restaurantId(), dishIds);
            var availableIds = rows.stream()
                    .filter(DishAvailabilityProjectionJpaEntity::isAvailable)
                    .map(DishAvailabilityProjectionJpaEntity::getDishId)
                    .collect(Collectors.toSet());
            if (!availableIds.containsAll(dishIds)) {
                throw new InvalidBasketException("One or more dishes are not available");
            }
        }

        Order newOrder = Order.create(
                command.restaurantId(),
                command.pickupAddress(),
                command.pickupCoordinates(),
                command.dropoffAddress(),
                command.dropoffCoordinates()
        );

        updateOrderPorts.forEach(port -> port.update(newOrder));
        return newOrder;
    }
}
