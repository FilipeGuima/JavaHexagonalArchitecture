package kdg.be.prog6.restaurant.core;

import kdg.be.prog6.restaurant.domain.Dish;
import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.domain.RestaurantId;
import kdg.be.prog6.restaurant.domain.exceptions.DishNameNotUniqueException;
import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;
import kdg.be.prog6.restaurant.port.in.AddDishToDraftsCommand;
import kdg.be.prog6.restaurant.port.in.AddDishToDraftsUseCase;
import kdg.be.prog6.restaurant.port.out.LoadRestaurantPort;
import kdg.be.prog6.restaurant.port.out.UpdateRestaurantPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AddDishToDraftsUseCaseImpl implements AddDishToDraftsUseCase {

    private final LoadRestaurantPort loadRestaurantPort;
    private final List<UpdateRestaurantPort> updateRestaurantPorts;

    public AddDishToDraftsUseCaseImpl(LoadRestaurantPort loadRestaurantPort, List<UpdateRestaurantPort> updateRestaurantPorts) {
        this.loadRestaurantPort = loadRestaurantPort;
        this.updateRestaurantPorts = updateRestaurantPorts;
    }

    @Override
    @Transactional
    public Restaurant addDishToDrafts(AddDishToDraftsCommand command) throws RestaurantNotFoundException {
        // TODO: a LoadRestaurantPort.loadById(RestaurantId) method
        RestaurantId restaurantId = RestaurantId.of(command.restaurantId());
        Restaurant restaurant = loadRestaurantPort.loadById(restaurantId)
                .orElseThrow(() -> RestaurantId.notFound(restaurantId));

        Dish newDish = Dish.createDraft(
                command.name(),
                command.type(),
                command.foodTag(),
                command.description(),
                command.price(),
                command.picture()
        );

        try {
            restaurant.addDishToMenu(newDish);
        } catch (DishNameNotUniqueException e) {
            throw e;    
        }

        updateRestaurantPorts.forEach(port -> port.update(restaurant));

        return restaurant;
    }
}