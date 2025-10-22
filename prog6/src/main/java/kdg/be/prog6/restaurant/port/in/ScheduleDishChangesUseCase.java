package kdg.be.prog6.restaurant.port.in;

import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ScheduleDishChangesUseCase {
    UUID schedule(ScheduleDishChangesCommand command) throws RestaurantNotFoundException;

    record ScheduleDishChangesCommand(
            UUID restaurantId,
            Instant scheduledAt,
            List<ChangeItem> changes
    ) {}

    enum Action { PUBLISH, UNPUBLISH }

    record ChangeItem(UUID dishId, Action action) {}
}
