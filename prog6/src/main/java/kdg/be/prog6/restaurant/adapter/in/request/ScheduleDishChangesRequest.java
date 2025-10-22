package kdg.be.prog6.restaurant.adapter.in.request;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ScheduleDishChangesRequest(
        Instant scheduledAt,
        List<Item> changes
) {
    public record Item(UUID dishId, Action action) {}
    public enum Action { PUBLISH, UNPUBLISH }
}

