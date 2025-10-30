package kdg.be.prog6.order.adapter.out;

import kdg.be.prog6.order.port.out.LoadDishInfoPort;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class DishInfoProjectionAdapter implements LoadDishInfoPort {

    private final DishInfoProjectionRepository repository;

    public DishInfoProjectionAdapter(DishInfoProjectionRepository repository) {
        this.repository = repository;
    }

    @Override
    public Map<UUID, DishInfoView> loadInfoByDishId(UUID restaurantId, Collection<UUID> dishIds) {
        return repository.findAllByRestaurantIdAndDishIds(restaurantId, dishIds)
                .stream()
                .collect(Collectors.toMap(
                        DishInfoProjectionJpaEntity::getDishId,
                        e -> new DishInfoView(e.getDishId(), e.getDishName(), e.getPrice())
                ));
    }
}

