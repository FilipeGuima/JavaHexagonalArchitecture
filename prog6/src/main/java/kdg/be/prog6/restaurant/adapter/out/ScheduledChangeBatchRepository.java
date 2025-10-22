package kdg.be.prog6.restaurant.adapter.out;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ScheduledChangeBatchRepository extends JpaRepository<ScheduledChangeBatchJpaEntity, UUID> {

    @Query("select b from ScheduledChangeBatchJpaEntity b where b.status = 'PENDING' and b.scheduledAt <= ?1")
    List<ScheduledChangeBatchJpaEntity> findDue(Instant now);
}

