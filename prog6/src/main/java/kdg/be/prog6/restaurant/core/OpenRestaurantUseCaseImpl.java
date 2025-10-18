package kdg.be.prog6.restaurant.core;


import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.port.in.OpenRestaurantCommand;
import kdg.be.prog6.restaurant.port.in.OpenRestaurantUseCase;
import kdg.be.prog6.restaurant.port.out.UpdateRestaurantPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OpenRestaurantUseCaseImpl implements OpenRestaurantUseCase {
    private final Logger logger = LoggerFactory.getLogger(OpenRestaurantUseCaseImpl.class);

    private final List<UpdateRestaurantPort> updateRestaurantPorts;


    public OpenRestaurantUseCaseImpl(List<UpdateRestaurantPort> updateRestaurantPorts) {
        this.updateRestaurantPorts = updateRestaurantPorts;
    }

    @Override
    @Transactional
    public Restaurant openRestaurant(OpenRestaurantCommand command) {
        Restaurant restaurant = new Restaurant(
                command.ownerId(),
                command.fullAddress(),
                command.cuisine(),
                command.name(),
                command.pictureUrls(),
                command.openingHours(),
                command.defaultPreparationTime()
        );

        updateRestaurantPorts.forEach(port -> port.update(restaurant));

        logger.info("Opened new restaurant: {}", restaurant.getName());

        return restaurant;
    }
}