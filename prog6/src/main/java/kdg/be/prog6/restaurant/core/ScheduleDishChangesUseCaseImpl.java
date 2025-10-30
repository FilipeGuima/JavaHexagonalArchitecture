package kdg.be.prog6.restaurant.core;

import kdg.be.prog6.restaurant.port.in.ScheduleDishChangesCommand;
import kdg.be.prog6.restaurant.port.in.ScheduleDishChangesUseCase;
import kdg.be.prog6.restaurant.port.out.SaveScheduledChangePort;
import kdg.be.prog6.restaurant.port.out.SaveScheduledChangePort.Change;
import kdg.be.prog6.restaurant.port.out.SaveScheduledChangePort.ScheduledChangeBatch;
import kdg.be.prog6.restaurant.port.out.SaveScheduledChangePort.Status;
import kdg.be.prog6.restaurant.port.out.LoadRestaurantPort;
import kdg.be.prog6.restaurant.domain.RestaurantId;
import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;
import kdg.be.prog6.restaurant.domain.exceptions.InvalidScheduleDishChangesRequestException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Service
public class ScheduleDishChangesUseCaseImpl implements ScheduleDishChangesUseCase {

    private final Logger logger = LoggerFactory.getLogger(ScheduleDishChangesUseCaseImpl.class);

    private final SaveScheduledChangePort scheduledChangePort;
    private final LoadRestaurantPort loadRestaurantPort;

    public ScheduleDishChangesUseCaseImpl(SaveScheduledChangePort scheduledChangePort,
                                          LoadRestaurantPort loadRestaurantPort) {
        this.scheduledChangePort = scheduledChangePort;
        this.loadRestaurantPort = loadRestaurantPort;
    }

    @Override
    @Transactional
    public UUID schedule(ScheduleDishChangesCommand command) throws RestaurantNotFoundException {

        RestaurantId restaurantId = RestaurantId.of(command.restaurantId());
        var restaurantOpt = loadRestaurantPort.loadById(restaurantId);
        if (restaurantOpt.isEmpty()) {
            throw new RestaurantNotFoundException(String.format("Restaurant with ID %s was not found", restaurantId.uuid()));
        }

        Set<UUID> seen = new HashSet<>();
        for (var item : command.changes()) {
            if (!seen.add(item.dishId())) {
                throw new InvalidScheduleDishChangesRequestException("Duplicate dish id in changes: " + item.dishId());
            }
            boolean exists = restaurantOpt.get().getMenu().stream().anyMatch(d -> d.getDishId().uuid().equals(item.dishId()));
            if (!exists) {
                throw new InvalidScheduleDishChangesRequestException("Dish " + item.dishId() + " does not belong to restaurant");
            }
        }

        logger.info("Scheduling {} change(s) for restaurant {} at {}", command.changes().size(), restaurantId.uuid(), command.scheduledAt());

        var batch = new ScheduledChangeBatch(
                UUID.randomUUID(),
                command.restaurantId(),
                command.scheduledAt(),
                command.changes().stream().map(i -> new Change(i.dishId(), switch (i.action()) {
                    case PUBLISH -> SaveScheduledChangePort.Action.PUBLISH;
                    case UNPUBLISH -> SaveScheduledChangePort.Action.UNPUBLISH;
                })).toList(),
                Status.PENDING
        );
        UUID id = scheduledChangePort.store(batch);
        logger.info("Scheduled batch {} for restaurant {} with {} change(s) at {}", id, restaurantId.uuid(), command.changes().size(), command.scheduledAt());
        return id;
    }
}
