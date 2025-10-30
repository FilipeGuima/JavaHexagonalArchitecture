package kdg.be.prog6.restaurant.core;

import kdg.be.prog6.restaurant.adapter.in.response.OwnerRestaurantDto;
import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.domain.RestaurantId;
import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;
import kdg.be.prog6.restaurant.port.in.UnpublishDishCommand;
import kdg.be.prog6.restaurant.port.in.UnpublishDishUseCase;
import kdg.be.prog6.restaurant.port.out.LoadRestaurantPort;
import kdg.be.prog6.restaurant.port.out.SaveRestaurantPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UnpublishDishUseCaseImpl implements UnpublishDishUseCase {

    private final Logger logger = LoggerFactory.getLogger(UnpublishDishUseCaseImpl.class);

    private final LoadRestaurantPort loadRestaurantPort;
    private final SaveRestaurantPort saveRestaurantPort;
    private final ApplicationEventPublisher eventPublisher;

    public UnpublishDishUseCaseImpl(LoadRestaurantPort loadRestaurantPort,
                                    SaveRestaurantPort saveRestaurantPort,
                                    ApplicationEventPublisher eventPublisher) {
        this.loadRestaurantPort = loadRestaurantPort;
        this.saveRestaurantPort = saveRestaurantPort;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public OwnerRestaurantDto unpublishDish(UnpublishDishCommand command) throws RestaurantNotFoundException {
        RestaurantId restaurantId = RestaurantId.of(command.restaurantId());
        Restaurant restaurant = loadRestaurantPort.loadById(restaurantId)
                .orElseThrow(() -> new RestaurantNotFoundException(String.format("Restaurant with ID %s was not found", restaurantId.uuid())));

        logger.info("Unpublishing dish {} for restaurant {}", command.dishId(), restaurantId.uuid());
        restaurant.unpublishDish(new kdg.be.prog6.restaurant.domain.DishId(command.dishId()));

        saveRestaurantPort.update(restaurant);
        restaurant.getDomainEvents().forEach(eventPublisher::publishEvent);
        restaurant.getDomainEvents().clear();
        logger.info("Unpublished dish {} for restaurant {}", command.dishId(), restaurantId.uuid());

        return OwnerRestaurantDtoMapper.toDto(restaurant);
    }
}
