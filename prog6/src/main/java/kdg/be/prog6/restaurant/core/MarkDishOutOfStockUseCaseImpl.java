package kdg.be.prog6.restaurant.core;

import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.domain.RestaurantId;
import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;
import kdg.be.prog6.restaurant.port.in.MarkDishOutOfStockCommand;
import kdg.be.prog6.restaurant.port.in.MarkDishOutOfStockUseCase;
import kdg.be.prog6.restaurant.port.out.LoadRestaurantPort;
import kdg.be.prog6.restaurant.port.out.UpdateRestaurantPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MarkDishOutOfStockUseCaseImpl implements MarkDishOutOfStockUseCase {

    private final Logger logger = LoggerFactory.getLogger(MarkDishOutOfStockUseCaseImpl.class);

    private final LoadRestaurantPort loadRestaurantPort;
    private final List<UpdateRestaurantPort> updateRestaurantPorts;

    public MarkDishOutOfStockUseCaseImpl(LoadRestaurantPort loadRestaurantPort, List<UpdateRestaurantPort> updateRestaurantPorts) {
        this.loadRestaurantPort = loadRestaurantPort;
        this.updateRestaurantPorts = updateRestaurantPorts;
    }

    @Override
    @Transactional
    public Restaurant markOutOfStock(MarkDishOutOfStockCommand command) throws RestaurantNotFoundException {
        RestaurantId restaurantId = RestaurantId.of(command.restaurantId());
        Restaurant restaurant = loadRestaurantPort.loadById(restaurantId)
                .orElseThrow(() -> RestaurantId.notFound(restaurantId));

        logger.info("Marking dish {} as OUT_OF_STOCK for restaurant {}", command.dishId(), restaurantId.uuid());
        restaurant.markOutOfStock(new kdg.be.prog6.restaurant.domain.DishId(command.dishId()));

        updateRestaurantPorts.forEach(port -> port.update(restaurant));
        logger.info("Marked dish {} as OUT_OF_STOCK for restaurant {}", command.dishId(), restaurantId.uuid());

        return restaurant;
    }
}
