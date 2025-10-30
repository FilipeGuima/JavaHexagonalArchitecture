package kdg.be.prog6.restaurant.core;

import kdg.be.prog6.restaurant.adapter.in.response.OwnerRestaurantDto;
import kdg.be.prog6.restaurant.domain.Dish;
import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.domain.RestaurantId;
import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;
import kdg.be.prog6.restaurant.port.in.AddDishToDraftsCommand;
import kdg.be.prog6.restaurant.port.in.AddDishToDraftsUseCase;
import kdg.be.prog6.restaurant.port.out.LoadRestaurantPort;
import kdg.be.prog6.restaurant.port.out.SaveRestaurantPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AddDishToDraftsUseCaseImpl implements AddDishToDraftsUseCase {

    private final Logger logger = LoggerFactory.getLogger(AddDishToDraftsUseCaseImpl.class);

    private final LoadRestaurantPort loadRestaurantPort;
    private final SaveRestaurantPort saveRestaurantPort;
    private final ApplicationEventPublisher eventPublisher;

    public AddDishToDraftsUseCaseImpl(LoadRestaurantPort loadRestaurantPort,
                                      SaveRestaurantPort saveRestaurantPort,
                                      ApplicationEventPublisher eventPublisher) {
        this.loadRestaurantPort = loadRestaurantPort;
        this.saveRestaurantPort = saveRestaurantPort;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public OwnerRestaurantDto addDishToDrafts(AddDishToDraftsCommand command) throws RestaurantNotFoundException {
        RestaurantId restaurantId = RestaurantId.of(command.restaurantId());
        Restaurant restaurant = loadRestaurantPort.loadById(restaurantId)
                .orElseThrow(() -> new RestaurantNotFoundException("Restaurant not found: " + restaurantId.uuid()));
        Dish newDish = Dish.createDraft(
                command.name(),
                command.type(),
                command.foodTags(),
                command.description(),
                command.price(),
                command.picture()
        );

        restaurant.addDishToMenu(newDish);

        saveRestaurantPort.update(restaurant);
        restaurant.getDomainEvents().forEach(eventPublisher::publishEvent);
        restaurant.getDomainEvents().clear();

        logger.info("Added draft dish '{}' to restaurant {}", newDish.getDishName(), restaurant.getRestaurantId().uuid());

        return OwnerRestaurantDtoMapper.toDto(restaurant);
    }
}