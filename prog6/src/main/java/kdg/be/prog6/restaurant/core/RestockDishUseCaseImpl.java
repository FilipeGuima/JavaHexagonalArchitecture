package kdg.be.prog6.restaurant.core;

import kdg.be.prog6.restaurant.domain.DishId;
import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.domain.RestaurantId;
import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;
import kdg.be.prog6.restaurant.port.in.RestockDishCommand;
import kdg.be.prog6.restaurant.port.in.RestockDishUseCase;
import kdg.be.prog6.restaurant.port.out.LoadRestaurantPort;
import kdg.be.prog6.restaurant.port.out.UpdateRestaurantPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RestockDishUseCaseImpl implements RestockDishUseCase {

    private final Logger logger = LoggerFactory.getLogger(RestockDishUseCaseImpl.class);

    private final LoadRestaurantPort loadRestaurantPort;
    private final List<UpdateRestaurantPort> updateRestaurantPorts;

    public RestockDishUseCaseImpl(LoadRestaurantPort loadRestaurantPort, List<UpdateRestaurantPort> updateRestaurantPorts) {
        this.loadRestaurantPort = loadRestaurantPort;
        this.updateRestaurantPorts = updateRestaurantPorts;
    }

    @Override
    @Transactional
    public Restaurant restockDish(RestockDishCommand command) throws RestaurantNotFoundException {
        RestaurantId restaurantId = RestaurantId.of(command.restaurantId());
        Restaurant restaurant = loadRestaurantPort.loadById(restaurantId)
                .orElseThrow(() -> RestaurantId.notFound(restaurantId));

        logger.info("Restocking dish {} for restaurant {}", command.dishId(), restaurantId.uuid());
        restaurant.markBackInStock(new DishId(command.dishId()));

        updateRestaurantPorts.forEach(port -> port.update(restaurant));
        logger.info("Restocked dish {} for restaurant {}", command.dishId(), restaurantId.uuid());

        return restaurant;
    }
}
