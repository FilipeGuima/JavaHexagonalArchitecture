package kdg.be.prog6.restaurant.core;

import kdg.be.prog6.restaurant.adapter.in.response.OwnerRestaurantDto;
import kdg.be.prog6.restaurant.domain.Dish;
import kdg.be.prog6.restaurant.domain.DishStatus;
import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.domain.RestaurantId;
import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;
import kdg.be.prog6.restaurant.domain.exceptions.TooManyPublishedDishesException;
import kdg.be.prog6.restaurant.port.in.ApplyAllPendingDishChangesCommand;
import kdg.be.prog6.restaurant.port.in.ApplyAllPendingDishChangesUseCase;
import kdg.be.prog6.restaurant.port.out.LoadRestaurantPort;
import kdg.be.prog6.restaurant.port.out.SaveRestaurantPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ApplyAllPendingDishChangesUseCaseImpl implements ApplyAllPendingDishChangesUseCase {

    private final Logger logger = LoggerFactory.getLogger(ApplyAllPendingDishChangesUseCaseImpl.class);

    private final LoadRestaurantPort loadRestaurantPort;
    private final SaveRestaurantPort saveRestaurantPort;
    private final ApplicationEventPublisher eventPublisher;

    public ApplyAllPendingDishChangesUseCaseImpl(LoadRestaurantPort loadRestaurantPort,
                                                 SaveRestaurantPort saveRestaurantPort,
                                                 ApplicationEventPublisher eventPublisher) {
        this.loadRestaurantPort = loadRestaurantPort;
        this.saveRestaurantPort = saveRestaurantPort;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public OwnerRestaurantDto applyAllPendingDishChanges(ApplyAllPendingDishChangesCommand command) throws RestaurantNotFoundException, TooManyPublishedDishesException {
        RestaurantId restaurantId = RestaurantId.of(command.restaurantId());
        Restaurant restaurant = loadRestaurantPort.loadById(restaurantId)
                .orElseThrow(() -> new RestaurantNotFoundException("Restaurant not found: " + restaurantId.uuid()));

        long drafts = restaurant.getMenu().stream().filter(d -> d.getStatus() == DishStatus.DRAFT).count();
        logger.info("Applying pending dish changes for restaurant {} ({} draft dishes)", restaurantId.uuid(), drafts);
        for (Dish dish : restaurant.getMenu()) {
            if (dish.getStatus() == DishStatus.DRAFT) {
                restaurant.publishDish(dish.getDishId());
            }
        }

        saveRestaurantPort.update(restaurant);
        restaurant.getDomainEvents().forEach(eventPublisher::publishEvent);
        restaurant.getDomainEvents().clear();
        logger.info("Applied pending dish changes for restaurant {}", restaurantId.uuid());

        return OwnerRestaurantDtoMapper.toDto(restaurant);
    }
}
