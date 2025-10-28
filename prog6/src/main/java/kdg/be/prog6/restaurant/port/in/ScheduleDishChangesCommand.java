package kdg.be.prog6.restaurant.port.in;

import kdg.be.prog6.restaurant.domain.exceptions.InvalidScheduleDishChangesRequestException;
import org.springframework.util.Assert;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public record ScheduleDishChangesCommand(
        UUID restaurantId,
        Instant scheduledAt,
        List<ScheduleDishChangesUseCase.ChangeItem> changes
) {
    public ScheduleDishChangesCommand {
        Assert.notNull(restaurantId, "restaurantId is required");
        Assert.notNull(scheduledAt, "scheduledAt is required");
        if (scheduledAt.isBefore(Instant.now().minusSeconds(1))) {
            throw new InvalidScheduleDishChangesRequestException("scheduledAt must be in the future");
        }
        if (changes == null || changes.isEmpty()) {
            throw new InvalidScheduleDishChangesRequestException("At least one change must be provided");
        }
        Set<UUID> seen = new HashSet<>();
        for (ScheduleDishChangesUseCase.ChangeItem item : changes) {
            Assert.notNull(item, "change item must not be null");
            Assert.notNull(item.dishId(), "dishId is required");
            Assert.notNull(item.action(), "action is required");
            if (!seen.add(item.dishId())) {
                throw new InvalidScheduleDishChangesRequestException("Duplicate dish id in changes: " + item.dishId());
            }
        }
    }
}

