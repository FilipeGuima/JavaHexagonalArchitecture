package kdg.be.prog6.order.adapter.out;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RestaurantInfoProjectionRepository extends JpaRepository<RestaurantInfoProjectionJpaEntity, UUID> {
    Optional<RestaurantInfoProjectionJpaEntity> findByRestaurantId(UUID restaurantId);

    @Query("select case when count(r)>0 then true else false end from RestaurantInfoProjectionJpaEntity r where r.restaurantId = :restaurantId and r.ownerId = :ownerId")
    boolean existsByRestaurantIdAndOwnerId(@Param("restaurantId") UUID restaurantId, @Param("ownerId") UUID ownerId);
}
