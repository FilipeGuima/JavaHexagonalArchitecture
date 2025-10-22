package kdg.be.prog6.restaurant.port.out;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ScheduledChangePort {
    UUID store(ScheduledChangeBatch batch);

    List<ScheduledChangeBatch> findDue(Instant now);

    void markApplied(UUID batchId, Instant appliedAt);

    void markFailed(UUID batchId, String errorMessage);

    record ScheduledChangeBatch(
            UUID id,
            UUID restaurantId,
            Instant scheduledAt,
            List<Change> changes,
            Status status
    ) {}

    record Change(UUID dishId, Action action) {}

    enum Action { PUBLISH, UNPUBLISH }

    enum Status { PENDING, APPLIED, FAILED }
}