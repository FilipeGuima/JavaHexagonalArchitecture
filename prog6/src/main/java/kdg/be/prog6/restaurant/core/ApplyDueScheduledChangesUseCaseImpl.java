package kdg.be.prog6.restaurant.core;

import kdg.be.prog6.restaurant.domain.DishId;
import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.domain.RestaurantId;
import kdg.be.prog6.restaurant.domain.exceptions.DishNotFoundException;
import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;
import kdg.be.prog6.restaurant.domain.exceptions.TooManyPublishedDishesException;
import kdg.be.prog6.restaurant.port.in.ApplyDueScheduledChangesUseCase;
import kdg.be.prog6.restaurant.port.out.LoadRestaurantPort;
import kdg.be.prog6.restaurant.port.out.LoadScheduledChangePort;
import kdg.be.prog6.restaurant.port.out.SaveScheduledChangePort.ScheduledChangeBatch;
import kdg.be.prog6.restaurant.port.out.SaveRestaurantPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class ApplyDueScheduledChangesUseCaseImpl implements ApplyDueScheduledChangesUseCase {

    private static final Logger log = LoggerFactory.getLogger(ApplyDueScheduledChangesUseCaseImpl.class);

    private final LoadScheduledChangePort scheduledChangePort;
    private final LoadRestaurantPort loadRestaurantPort;
    private final SaveRestaurantPort saveRestaurantPort;
    private final ApplicationEventPublisher eventPublisher;

    public ApplyDueScheduledChangesUseCaseImpl(LoadScheduledChangePort scheduledChangePort,
                                               LoadRestaurantPort loadRestaurantPort,
                                               SaveRestaurantPort saveRestaurantPort,
                                               ApplicationEventPublisher eventPublisher) {
        this.scheduledChangePort = scheduledChangePort;
        this.loadRestaurantPort = loadRestaurantPort;
        this.saveRestaurantPort = saveRestaurantPort;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public void applyDueScheduledChanges() {
        var due = scheduledChangePort.findDue(Instant.now());
        for (var batch : due) {
            try {
                applyBatch(batch);
                scheduledChangePort.markApplied(batch.id(), Instant.now());
            } catch (RestaurantNotFoundException | TooManyPublishedDishesException | DishNotFoundException e) {
                log.warn("Failed to apply scheduled batch {}: {}", batch.id(), e.getMessage());
                scheduledChangePort.markFailed(batch.id(), e.getMessage());
            } catch (RuntimeException e) {
                log.error("Unexpected error applying batch {}", batch.id(), e);
                scheduledChangePort.markFailed(batch.id(), e.getMessage());
            }
        }
    }

    protected void applyBatch(ScheduledChangeBatch batch) throws RestaurantNotFoundException, TooManyPublishedDishesException {
        RestaurantId restaurantId = RestaurantId.of(batch.restaurantId());
        Restaurant restaurant = loadRestaurantPort.loadById(restaurantId)
                .orElseThrow(() -> new RestaurantNotFoundException(String.format("Restaurant with ID %s was not found", restaurantId.uuid())));

        for (var change : batch.changes()) {
            DishId dishId = DishId.of(change.dishId());
            switch (change.action()) {
                case PUBLISH -> restaurant.publishDish(dishId);
                case UNPUBLISH -> restaurant.unpublishDish(dishId);
            }
        }
        saveRestaurantPort.update(restaurant);
        restaurant.getDomainEvents().forEach(eventPublisher::publishEvent);
        restaurant.getDomainEvents().clear();
    }
}
