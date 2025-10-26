package kdg.be.prog6.restaurant.core;

import kdg.be.prog6.restaurant.port.in.ScheduleDishChangesUseCase;
import kdg.be.prog6.restaurant.port.out.ScheduledChangePort;
import kdg.be.prog6.restaurant.port.out.ScheduledChangePort.Change;
import kdg.be.prog6.restaurant.port.out.ScheduledChangePort.ScheduledChangeBatch;
import kdg.be.prog6.restaurant.port.out.ScheduledChangePort.Status;
import kdg.be.prog6.restaurant.port.out.LoadRestaurantPort;
import kdg.be.prog6.restaurant.domain.RestaurantId;
import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;
import kdg.be.prog6.restaurant.domain.exceptions.InvalidScheduleDishChangesRequestException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class ScheduleDishChangesUseCaseImpl implements ScheduleDishChangesUseCase {

    private final Logger logger = LoggerFactory.getLogger(ScheduleDishChangesUseCaseImpl.class);

    private final ScheduledChangePort scheduledChangePort;
    private final LoadRestaurantPort loadRestaurantPort;

    public ScheduleDishChangesUseCaseImpl(ScheduledChangePort scheduledChangePort,
                                          LoadRestaurantPort loadRestaurantPort) {
        this.scheduledChangePort = scheduledChangePort;
        this.loadRestaurantPort = loadRestaurantPort;
    }

    @Override
    @Transactional
    public UUID schedule(ScheduleDishChangesCommand command) throws RestaurantNotFoundException {
        if (command == null || command.changes() == null || command.changes().isEmpty()) {
            throw new InvalidScheduleDishChangesRequestException("At least one change must be provided");
        }
        if (command.scheduledAt() == null || command.scheduledAt().isBefore(Instant.now().minusSeconds(1))) {
            throw new InvalidScheduleDishChangesRequestException("scheduledAt must be in the future");
        }

        RestaurantId restaurantId = RestaurantId.of(command.restaurantId());
        var restaurantOpt = loadRestaurantPort.loadById(restaurantId);
        if (restaurantOpt.isEmpty()) {
            throw RestaurantId.notFound(restaurantId);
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

        List<Change> changes = new ArrayList<>();
        for (var c : command.changes()) {
            changes.add(new Change(c.dishId(), switch (c.action()) {
                case PUBLISH -> ScheduledChangePort.Action.PUBLISH;
                case UNPUBLISH -> ScheduledChangePort.Action.UNPUBLISH;
            }));
        }

        ScheduledChangeBatch batch = new ScheduledChangeBatch(
                UUID.randomUUID(),
                command.restaurantId(),
                command.scheduledAt(),
                changes,
                Status.PENDING
        );
        UUID batchId = scheduledChangePort.store(batch);
        logger.info("Scheduled batch {} for restaurant {} with {} change(s) at {}", batchId, restaurantId.uuid(), changes.size(), command.scheduledAt());
        return batchId;
    }
}
