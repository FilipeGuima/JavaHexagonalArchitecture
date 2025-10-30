package kdg.be.prog6.order.adapter.out;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface DishInfoProjectionRepository extends JpaRepository<DishInfoProjectionJpaEntity, DishInfoProjectionJpaEntity.Key> {

    @Query("select d from DishInfoProjectionJpaEntity d where d.id.restaurantId = :restaurantId and d.id.dishId in :dishIds")
    List<DishInfoProjectionJpaEntity> findAllByRestaurantIdAndDishIds(@Param("restaurantId") UUID restaurantId,
                                                                      @Param("dishIds") Collection<UUID> dishIds);
}
