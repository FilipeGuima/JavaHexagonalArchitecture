package kdg.be.prog6.restaurant.port.out;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface SaveScheduledChangePort {
    UUID store(ScheduledChangeBatch batch);

    public class ScheduledChangeBatch {
        private final UUID id;
        private final UUID restaurantId;
        private final Instant scheduledAt;
        private final List<Change> changes;
        private final Status status;

        public ScheduledChangeBatch(UUID id, UUID restaurantId, Instant scheduledAt, List<Change> changes, Status status) {
            this.id = id;
            this.restaurantId = restaurantId;
            this.scheduledAt = scheduledAt;
            this.changes = changes;
            this.status = status;
        }
        public UUID id() { return id; }
        public UUID restaurantId() { return restaurantId; }
        public Instant scheduledAt() { return scheduledAt; }
        public List<Change> changes() { return changes; }
        public Status status() { return status; }
    }

    public class Change {
        private final UUID dishId;
        private final Action action;
        public Change(UUID dishId, Action action) {
            this.dishId = dishId;
            this.action = action;
        }
        public UUID dishId() { return dishId; }
        public Action action() { return action; }
    }

    enum Action { PUBLISH, UNPUBLISH }

    enum Status { PENDING, APPLIED, FAILED }
}
