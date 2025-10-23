package kdg.be.prog6.restaurant.core;

import kdg.be.prog6.restaurant.domain.Dish;
import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.domain.RestaurantId;
import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;
import kdg.be.prog6.restaurant.port.in.AddDishToDraftsCommand;
import kdg.be.prog6.restaurant.port.in.AddDishToDraftsUseCase;
import kdg.be.prog6.restaurant.port.out.LoadRestaurantPort;
import kdg.be.prog6.restaurant.port.out.UpdateRestaurantPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AddDishToDraftsUseCaseImpl implements AddDishToDraftsUseCase {

    private final Logger logger = LoggerFactory.getLogger(AddDishToDraftsUseCaseImpl.class);

    private final LoadRestaurantPort loadRestaurantPort;
    private final List<UpdateRestaurantPort> updateRestaurantPorts;

    public AddDishToDraftsUseCaseImpl(LoadRestaurantPort loadRestaurantPort, List<UpdateRestaurantPort> updateRestaurantPorts) {
        this.loadRestaurantPort = loadRestaurantPort;
        this.updateRestaurantPorts = updateRestaurantPorts;
    }

    @Override
    @Transactional
    public Restaurant addDishToDrafts(AddDishToDraftsCommand command) throws RestaurantNotFoundException {
        RestaurantId restaurantId = RestaurantId.of(command.restaurantId());
        Restaurant restaurant = loadRestaurantPort.loadById(restaurantId)
                .orElseThrow(() -> RestaurantId.notFound(restaurantId));

        Dish newDish = Dish.createDraft(
                command.name(),
                command.type(),
                command.foodTags(),
                command.description(),
                command.price(),
                command.picture()
        );

        restaurant.addDishToMenu(newDish);

        updateRestaurantPorts.forEach(port -> port.update(restaurant));

        logger.info("Added draft dish '{}' to restaurant {}", newDish.getDishName(), restaurant.getRestaurantId().uuid());

        return restaurant;
    }
}