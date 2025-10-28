package kdg.be.prog6.restaurant.port.in;

import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;

import java.util.UUID;

public interface ScheduleDishChangesUseCase {
    UUID schedule(ScheduleDishChangesCommand command) throws RestaurantNotFoundException;

    enum Action { PUBLISH, UNPUBLISH }

    record ChangeItem(UUID dishId, Action action) {}
}
