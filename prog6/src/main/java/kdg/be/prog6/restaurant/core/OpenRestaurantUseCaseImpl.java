package kdg.be.prog6.restaurant.core;


import kdg.be.prog6.restaurant.adapter.out.RestaurantEventPublisher;
import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.domain.OwnerId;
import kdg.be.prog6.restaurant.domain.exceptions.OwnerNotFoundException;
import kdg.be.prog6.restaurant.port.in.OpenRestaurantCommand;
import kdg.be.prog6.restaurant.port.in.OpenRestaurantUseCase;
import kdg.be.prog6.restaurant.port.out.UpdateRestaurantPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class OpenRestaurantUseCaseImpl implements OpenRestaurantUseCase {
    private final Logger logger = LoggerFactory.getLogger(OpenRestaurantUseCaseImpl.class);

    private final List<UpdateRestaurantPort> updateRestaurantPorts;
    private final RestaurantEventPublisher eventPublisher;

    private static final UUID VALID_OWNER_ID = OwnerId.DEFAULT_OWNER.uuid();


    public OpenRestaurantUseCaseImpl(List<UpdateRestaurantPort> updateRestaurantPorts, RestaurantEventPublisher eventPublisher) {
        this.updateRestaurantPorts = updateRestaurantPorts;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public Restaurant openRestaurant(OpenRestaurantCommand command) throws OwnerNotFoundException {
        if (!command.ownerId().equals(VALID_OWNER_ID)) {
            throw new OwnerNotFoundException("Owner with ID " + command.ownerId() + " not found.");
        }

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

        eventPublisher.publish(restaurant);

        logger.info("Opened new restaurant: {}", restaurant.getName());

        return restaurant;
    }
}