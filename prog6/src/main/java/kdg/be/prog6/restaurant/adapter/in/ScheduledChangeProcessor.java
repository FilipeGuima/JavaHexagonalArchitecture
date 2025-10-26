package kdg.be.prog6.restaurant.adapter.in;

import kdg.be.prog6.restaurant.domain.DishId;
import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.domain.RestaurantId;
import kdg.be.prog6.restaurant.domain.exceptions.DishNotFoundException;
import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;
import kdg.be.prog6.restaurant.domain.exceptions.TooManyPublishedDishesException;
import kdg.be.prog6.restaurant.port.out.LoadRestaurantPort;
import kdg.be.prog6.restaurant.port.out.ScheduledChangePort;
import kdg.be.prog6.restaurant.port.out.UpdateRestaurantPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Component
public class ScheduledChangeProcessor {

    private static final Logger log = LoggerFactory.getLogger(ScheduledChangeProcessor.class);

    private final ScheduledChangePort scheduledChangePort;
    private final LoadRestaurantPort loadRestaurantPort;
    private final List<UpdateRestaurantPort> updateRestaurantPorts;

    public ScheduledChangeProcessor(ScheduledChangePort scheduledChangePort,
                                    LoadRestaurantPort loadRestaurantPort,
                                    List<UpdateRestaurantPort> updateRestaurantPorts) {
        this.scheduledChangePort = scheduledChangePort;
        this.loadRestaurantPort = loadRestaurantPort;
        this.updateRestaurantPorts = updateRestaurantPorts;
    }

    @Scheduled(fixedDelay = 30000)
    public void pollAndApply() {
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

    @Transactional
    protected void applyBatch(ScheduledChangePort.ScheduledChangeBatch batch) throws RestaurantNotFoundException, TooManyPublishedDishesException {
        RestaurantId restaurantId = RestaurantId.of(batch.restaurantId());
        Restaurant restaurant = loadRestaurantPort.loadById(restaurantId)
                .orElseThrow(() -> RestaurantId.notFound(restaurantId));

        for (var change : batch.changes()) {
            DishId dishId = DishId.of(change.dishId());
            switch (change.action()) {
                case PUBLISH -> restaurant.publishDish(dishId);
                case UNPUBLISH -> restaurant.unpublishDish(dishId);
            }
        }
        updateRestaurantPorts.forEach(port -> port.update(restaurant));
    }
}
