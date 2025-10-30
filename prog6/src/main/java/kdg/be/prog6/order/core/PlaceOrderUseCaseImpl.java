package kdg.be.prog6.order.core;

import kdg.be.prog6.order.adapter.in.response.OrderDto;
import kdg.be.prog6.order.domain.Order;
import kdg.be.prog6.order.domain.OrderItem;
import kdg.be.prog6.order.domain.exceptions.InvalidBasketException;
import kdg.be.prog6.order.port.in.PlaceOrderCommand;
import kdg.be.prog6.order.port.in.PlaceOrderUseCase;
import kdg.be.prog6.order.port.out.SaveOrderPort;
import kdg.be.prog6.order.port.out.LoadRestaurantAddressPort;
import kdg.be.prog6.common.geo.GeocodingPort;
import kdg.be.prog6.order.port.out.LoadDishAvailabilityPort;
import kdg.be.prog6.order.port.out.LoadDishInfoPort;
import kdg.be.prog6.order.port.out.LoadRestaurantInfoPort;
import kdg.be.prog6.common.Address;
import kdg.be.prog6.common.Coordinates;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class PlaceOrderUseCaseImpl implements PlaceOrderUseCase {

    private final SaveOrderPort saveOrderPort;
    private final LoadDishAvailabilityPort dishAvailabilityPort;
    private final LoadRestaurantInfoPort restaurantInfoPort;
    private final LoadRestaurantAddressPort restaurantAddressPort;
    private final GeocodingPort geocodingPort;
    private final LoadDishInfoPort dishInfoPort;
    private final ApplicationEventPublisher eventPublisher;

    public PlaceOrderUseCaseImpl(SaveOrderPort saveOrderPort,
                                 LoadDishAvailabilityPort dishAvailabilityPort,
                                 LoadRestaurantInfoPort restaurantInfoPort,
                                 LoadRestaurantAddressPort restaurantAddressPort,
                                 GeocodingPort geocodingPort,
                                 LoadDishInfoPort dishInfoPort,
                                 ApplicationEventPublisher eventPublisher) {
        this.saveOrderPort = saveOrderPort;
        this.dishAvailabilityPort = dishAvailabilityPort;
        this.restaurantInfoPort = restaurantInfoPort;
        this.restaurantAddressPort = restaurantAddressPort;
        this.geocodingPort = geocodingPort;
        this.dishInfoPort = dishInfoPort;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public OrderDto placeOrder(PlaceOrderCommand command) {
        boolean open = restaurantInfoPort.isRestaurantOpen(command.restaurantId()).orElse(false);
        if (!open) {
            throw new InvalidBasketException("Restaurant is closed");
        }

        List<UUID> dishIds = command.basket() == null ? List.of() :
                command.basket().stream().map(PlaceOrderCommand.BasketItem::dishId).toList();
        if (!dishIds.isEmpty()) {
            var availableIds = dishAvailabilityPort.findAvailableDishIds(command.restaurantId(), dishIds);
            if (!availableIds.containsAll(dishIds)) {
                throw new InvalidBasketException("One or more dishes are not available");
            }
        }

        Map<UUID, LoadDishInfoPort.DishInfoView> infoByDishId = dishInfoPort
                .loadInfoByDishId(command.restaurantId(), dishIds);
        if (!infoByDishId.keySet().containsAll(dishIds)) {
            throw new InvalidBasketException("One or more dishes are unknown for this restaurant");
        }

        String fullPickupAddress = restaurantAddressPort.findAddress(command.restaurantId())
                .orElseThrow(() -> new InvalidBasketException("Unknown restaurant"));
        Address pickupAddress = new Address(fullPickupAddress, null, null, null, null);
        Coordinates pickupCoordinates = geocodingPort.geocode(fullPickupAddress)
                .orElse(new Coordinates(0, 0));

        Order newOrder = Order.create(
                command.restaurantId(),
                pickupAddress,
                pickupCoordinates,
                command.dropoffAddress(),
                command.dropoffCoordinates(),
                command.customerName(),
                command.customerEmail(),
                command.basket() == null ? java.util.List.of() : command.basket().stream()
                        .map(b -> {
                            var info = infoByDishId.get(b.dishId());
                            return new OrderItem(b.dishId(), info.dishName(), b.quantity(), info.price());
                        })
                        .toList()
        );

        saveOrderPort.save(newOrder);
        newOrder.getDomainEvents().forEach(eventPublisher::publishEvent);
        newOrder.getDomainEvents().clear();
        return OrderDtoMapper.toDto(newOrder);
    }
}
