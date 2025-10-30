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
import kdg.be.prog6.common.events.payload.TimeRangePayload;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalTime;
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
    private final Clock clock;

    public PlaceOrderUseCaseImpl(SaveOrderPort saveOrderPort,
                                 LoadDishAvailabilityPort dishAvailabilityPort,
                                 LoadRestaurantInfoPort restaurantInfoPort,
                                 LoadRestaurantAddressPort restaurantAddressPort,
                                 GeocodingPort geocodingPort,
                                 LoadDishInfoPort dishInfoPort,
                                 ApplicationEventPublisher eventPublisher,
                                 Clock clock) {
        this.saveOrderPort = saveOrderPort;
        this.dishAvailabilityPort = dishAvailabilityPort;
        this.restaurantInfoPort = restaurantInfoPort;
        this.restaurantAddressPort = restaurantAddressPort;
        this.geocodingPort = geocodingPort;
        this.dishInfoPort = dishInfoPort;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Override
    @Transactional
    public OrderDto placeOrder(PlaceOrderCommand command) {
        boolean manuallyOpen = restaurantInfoPort.isRestaurantOpen(command.restaurantId()).orElse(false);
        if (!manuallyOpen) {
            throw new InvalidBasketException("Restaurant is closed");
        }

        Map<DayOfWeek, TimeRangePayload> openingHours = restaurantInfoPort.findOpeningHours(command.restaurantId())
                .orElse(Map.of());

        LocalTime now = LocalTime.now(clock);
        DayOfWeek today = DayOfWeek.from(clock.instant().atZone(clock.getZone()));

        TimeRangePayload todayHours = openingHours.get(today);

        if (todayHours == null || now.isBefore(todayHours.open()) || now.isAfter(todayHours.close())) {
            throw new InvalidBasketException("Restaurant is currently outside of opening hours");
        }

        List<UUID> dishIds = command.basket() == null ? List.of() :
                command.basket().stream().map(PlaceOrderCommand.BasketItem::dishId).toList();
        if (!dishIds.isEmpty()) {
            var dishStatuses = dishAvailabilityPort.getDishStatuses(command.restaurantId(), dishIds);
            for (UUID dishId : dishIds) {
                String status = dishStatuses.get(dishId);
                if (!"PUBLISHED".equals(status)) {
                    throw new InvalidBasketException("Dish " + dishId + " is not available for ordering.");
                }
            }
        }

        Map<UUID, LoadDishInfoPort.DishInfoView> infoByDishId = dishInfoPort
                .loadInfoByDishId(command.restaurantId(), dishIds);
        if (!infoByDishId.keySet().containsAll(dishIds)) {
            throw new InvalidBasketException("One or more dishes are unknown for this restaurant");
        }

        Address pickupAddress = restaurantAddressPort.findAddress(command.restaurantId())
                .orElseThrow(() -> new InvalidBasketException("Unknown restaurant"));
        String fullPickupAddress = formatAddress(pickupAddress);
        Coordinates pickupCoordinates = geocodingPort.geocode(fullPickupAddress)
                .orElse(new Coordinates(0, 0));

        Order newOrder = Order.create(
                command.restaurantId(),
                pickupAddress,
                pickupCoordinates,
                command.deliveryAddress(),
                command.deliveryCoordinates(),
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

    private static String formatAddress(Address a) {
        if (a == null) return "";
        StringBuilder sb = new StringBuilder();
        if (a.street() != null) sb.append(a.street());
        if (a.houseNumber() != null) sb.append(" ").append(a.houseNumber());
        if (a.postalCode() != null || a.city() != null) {
            sb.append(", ");
            if (a.postalCode() != null) sb.append(a.postalCode()).append(" ");
            if (a.city() != null) sb.append(a.city());
        }
        if (a.country() != null) sb.append(", ").append(a.country());
        return sb.toString();
    }
}
