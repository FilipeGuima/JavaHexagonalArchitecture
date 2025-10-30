package kdg.be.prog6.restaurant.core;

import kdg.be.prog6.restaurant.adapter.in.response.OwnerRestaurantDto;
import kdg.be.prog6.restaurant.domain.Dish;
import kdg.be.prog6.restaurant.domain.DishId;
import kdg.be.prog6.restaurant.domain.DishStatus;
import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.domain.RestaurantId;
import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;
import kdg.be.prog6.restaurant.port.in.UpdateDraftDishCommand;
import kdg.be.prog6.restaurant.port.in.UpdateDraftDishUseCase;
import kdg.be.prog6.restaurant.port.out.LoadRestaurantPort;
import kdg.be.prog6.restaurant.port.out.SaveRestaurantPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UpdateDraftDishUseCaseImpl implements UpdateDraftDishUseCase {

    private final Logger logger = LoggerFactory.getLogger(UpdateDraftDishUseCaseImpl.class);

    private final LoadRestaurantPort loadRestaurantPort;
    private final SaveRestaurantPort saveRestaurantPort;
    private final ApplicationEventPublisher eventPublisher;

    public UpdateDraftDishUseCaseImpl(LoadRestaurantPort loadRestaurantPort,
                                      SaveRestaurantPort saveRestaurantPort,
                                      ApplicationEventPublisher eventPublisher) {
        this.loadRestaurantPort = loadRestaurantPort;
        this.saveRestaurantPort = saveRestaurantPort;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public OwnerRestaurantDto updateDraftDish(UpdateDraftDishCommand command)
            throws RestaurantNotFoundException{

        RestaurantId restaurantId = RestaurantId.of(command.restaurantId());
        Restaurant restaurant = loadRestaurantPort.loadById(restaurantId)
                .orElseThrow(() -> new RestaurantNotFoundException(String.format("Restaurant with ID %s was not found", restaurantId.uuid())));

        Dish updatedDish = new Dish(
                new DishId(command.dishId()),
                command.name(),
                command.type(),
                command.foodTags(),
                command.description(),
                command.price(),
                command.picture(),
                DishStatus.DRAFT
        );

        logger.info("Updating draft dish {} for restaurant {}", command.dishId(), restaurantId.uuid());
        restaurant.updateDraftDish(new DishId(command.dishId()), updatedDish);

        saveRestaurantPort.update(restaurant);
        restaurant.getDomainEvents().forEach(eventPublisher::publishEvent);
        restaurant.getDomainEvents().clear();
        logger.info("Updated draft dish '{}' for restaurant {}", updatedDish.getDishName(), restaurantId.uuid());

        return OwnerRestaurantDtoMapper.toDto(restaurant);
    }
}