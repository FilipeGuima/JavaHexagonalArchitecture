package kdg.be.prog6.restaurant.core;

import kdg.be.prog6.restaurant.domain.DishId;
import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.domain.RestaurantId;
import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;
import kdg.be.prog6.restaurant.domain.exceptions.TooManyPublishedDishesException;
import kdg.be.prog6.restaurant.port.in.PublishDishCommand;
import kdg.be.prog6.restaurant.port.in.PublishDishUseCase;
import kdg.be.prog6.restaurant.port.out.LoadRestaurantPort;
import kdg.be.prog6.restaurant.port.out.UpdateRestaurantPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PublishDishUseCaseImpl implements PublishDishUseCase {

    private final Logger logger = LoggerFactory.getLogger(PublishDishUseCaseImpl.class);

    private final LoadRestaurantPort loadRestaurantPort;
    private final List<UpdateRestaurantPort> updateRestaurantPorts;

    public PublishDishUseCaseImpl(LoadRestaurantPort loadRestaurantPort, List<UpdateRestaurantPort> updateRestaurantPorts) {
        this.loadRestaurantPort = loadRestaurantPort;
        this.updateRestaurantPorts = updateRestaurantPorts;
    }

    @Override
    @Transactional
    public Restaurant publishDish(PublishDishCommand command)
            throws RestaurantNotFoundException, TooManyPublishedDishesException, IllegalStateException {

        RestaurantId restaurantId = RestaurantId.of(command.restaurantId());
        Restaurant restaurant = loadRestaurantPort.loadById(restaurantId)
                .orElseThrow(() -> RestaurantId.notFound(restaurantId));

        logger.info("Publishing dish {} for restaurant {}", command.dishId(), restaurantId.uuid());
        restaurant.publishDish(new DishId(command.dishId()));

        updateRestaurantPorts.forEach(port -> port.update(restaurant));
        logger.info("Published dish {} for restaurant {}", command.dishId(), restaurantId.uuid());

        return restaurant;
    }
}