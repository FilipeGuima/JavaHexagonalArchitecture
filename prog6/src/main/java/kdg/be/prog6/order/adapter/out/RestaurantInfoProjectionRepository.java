package kdg.be.prog6.order.adapter.out;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RestaurantInfoProjectionRepository extends JpaRepository<RestaurantInfoProjectionJpaEntity, UUID> {
    Optional<RestaurantInfoProjectionJpaEntity> findByRestaurantId(UUID restaurantId);
}
