package kdg.be.prog6.restaurant.port.out;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface LoadScheduledChangePort {
    List<SaveScheduledChangePort.ScheduledChangeBatch> findDue(Instant now);
    void markApplied(UUID batchId, Instant appliedAt);
    void markFailed(UUID batchId, String errorMessage);
}

