package kdg.be.prog6.order.adapter.out;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface OrderJpaRepository extends JpaRepository<OrderJpaEntity, UUID> {

    @Query("select o from OrderJpaEntity o where o.status = 'PENDING' and o.createdAt < :cutoff")
    List<OrderJpaEntity> findPendingOlderThan(@Param("cutoff") Instant cutoff);

    @Query("select count(o) from OrderJpaEntity o where o.restaurantId = :restaurantId and o.status in ('ACCEPTED', 'READY')")
    long countAcceptedByRestaurant(@Param("restaurantId") UUID restaurantId);
}
