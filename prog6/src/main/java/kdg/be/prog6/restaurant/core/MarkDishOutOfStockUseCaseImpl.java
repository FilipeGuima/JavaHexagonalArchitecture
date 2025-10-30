package kdg.be.prog6.restaurant.core;

import kdg.be.prog6.restaurant.adapter.in.response.OwnerRestaurantDto;
import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.domain.RestaurantId;
import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;
import kdg.be.prog6.restaurant.port.in.MarkDishOutOfStockCommand;
import kdg.be.prog6.restaurant.port.in.MarkDishOutOfStockUseCase;
import kdg.be.prog6.restaurant.port.out.LoadRestaurantPort;
import kdg.be.prog6.restaurant.port.out.SaveRestaurantPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MarkDishOutOfStockUseCaseImpl implements MarkDishOutOfStockUseCase {

    private final Logger logger = LoggerFactory.getLogger(MarkDishOutOfStockUseCaseImpl.class);

    private final LoadRestaurantPort loadRestaurantPort;
    private final SaveRestaurantPort saveRestaurantPort;
    private final ApplicationEventPublisher eventPublisher;

    public MarkDishOutOfStockUseCaseImpl(LoadRestaurantPort loadRestaurantPort,
                                         SaveRestaurantPort saveRestaurantPort,
                                         ApplicationEventPublisher eventPublisher) {
        this.loadRestaurantPort = loadRestaurantPort;
        this.saveRestaurantPort = saveRestaurantPort;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public OwnerRestaurantDto markOutOfStock(MarkDishOutOfStockCommand command) throws RestaurantNotFoundException {
        RestaurantId restaurantId = RestaurantId.of(command.restaurantId());
        Restaurant restaurant = loadRestaurantPort.loadById(restaurantId)
                .orElseThrow(() -> new RestaurantNotFoundException(String.format("Restaurant with ID %s was not found", restaurantId.uuid())));

        logger.info("Marking dish {} as OUT_OF_STOCK for restaurant {}", command.dishId(), restaurantId.uuid());
        restaurant.markOutOfStock(new kdg.be.prog6.restaurant.domain.DishId(command.dishId()));

        saveRestaurantPort.update(restaurant);
        restaurant.getDomainEvents().forEach(eventPublisher::publishEvent);
        restaurant.getDomainEvents().clear();
        logger.info("Marked dish {} as OUT_OF_STOCK for restaurant {}", command.dishId(), restaurantId.uuid());

        return OwnerRestaurantDtoMapper.toDto(restaurant);
    }
}
