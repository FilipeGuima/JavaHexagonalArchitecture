package kdg.be.prog6.restaurant.core;

import kdg.be.prog6.restaurant.adapter.in.response.OwnerRestaurantDto;
import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.domain.RestaurantId;
import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;
import kdg.be.prog6.restaurant.port.in.SetRestaurantOpenCommand;
import kdg.be.prog6.restaurant.port.in.SetRestaurantOpenUseCase;
import kdg.be.prog6.restaurant.port.out.LoadRestaurantPort;
import kdg.be.prog6.restaurant.port.out.SaveRestaurantPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SetRestaurantOpenUseCaseImpl implements SetRestaurantOpenUseCase {

    private final Logger logger = LoggerFactory.getLogger(SetRestaurantOpenUseCaseImpl.class);

    private final LoadRestaurantPort loadRestaurantPort;
    private final SaveRestaurantPort saveRestaurantPort;
    private final ApplicationEventPublisher eventPublisher;

    public SetRestaurantOpenUseCaseImpl(LoadRestaurantPort loadRestaurantPort,
                                        SaveRestaurantPort saveRestaurantPort,
                                        ApplicationEventPublisher eventPublisher) {
        this.loadRestaurantPort = loadRestaurantPort;
        this.saveRestaurantPort = saveRestaurantPort;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public OwnerRestaurantDto setRestaurantOpen(SetRestaurantOpenCommand command) throws RestaurantNotFoundException {
        RestaurantId restaurantId = RestaurantId.of(command.restaurantId());
        Restaurant restaurant = loadRestaurantPort.loadById(restaurantId)
                .orElseThrow(() -> new RestaurantNotFoundException(String.format("Restaurant with ID %s was not found", restaurantId.uuid())));

        if (command.open()) {
            logger.info("Opening restaurant {}", restaurantId.uuid());
            restaurant.openRestaurant();
        } else {
            logger.info("Closing restaurant {}", restaurantId.uuid());
            restaurant.closeRestaurant();
        }

        saveRestaurantPort.update(restaurant);
        restaurant.getDomainEvents().forEach(eventPublisher::publishEvent);
        restaurant.getDomainEvents().clear();
        logger.info("Restaurant {} is now {}", restaurantId.uuid(), restaurant.isOpen() ? "OPEN" : "CLOSED");

        return OwnerRestaurantDtoMapper.toDto(restaurant);
    }
}
