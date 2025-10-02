package kdg.be.prog6.restaurant.core;

import kdg.be.prog6.restaurant.domain.Owner;
import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.port.in.OpenRestaurantCommand;
import kdg.be.prog6.restaurant.port.in.OpenRestaurantUseCase;
import kdg.be.prog6.restaurant.port.out.LoadOwnerPort;
import kdg.be.prog6.restaurant.port.out.SaveOwnerPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class OpenRestaurantUseCaseImpl implements OpenRestaurantUseCase {
    private final Logger logger = LoggerFactory.getLogger(OpenRestaurantUseCaseImpl.class);

    private final LoadOwnerPort loadOwnerPort;
    private final SaveOwnerPort saveOwnerPort;

    public OpenRestaurantUseCaseImpl(LoadOwnerPort loadOwnerPort, SaveOwnerPort saveOwnerPort) {
        this.loadOwnerPort = loadOwnerPort;
        this.saveOwnerPort = saveOwnerPort;
    }

    @Override
    public Restaurant openRestaurant(OpenRestaurantCommand command) {
        Owner owner = this.loadOwnerPort.loadBy(command.ownerId())
                .orElseThrow(() -> new IllegalStateException("Owner not found"));

        Restaurant restaurant = new Restaurant(
                command.fullAddress(),
                command.cuisine(),
                command.name(),
                command.pictureUrls(),
                command.openingHours(),
                command.defaultPreparationTime()
        );

        owner.registerNewRestaurant(restaurant);

        saveOwnerPort.save(owner);

        return restaurant;
    }
}