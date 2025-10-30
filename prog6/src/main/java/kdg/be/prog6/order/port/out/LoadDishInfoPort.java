package kdg.be.prog6.order.port.out;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;

public interface LoadDishInfoPort {
    Map<UUID, DishInfoView> loadInfoByDishId(UUID restaurantId, Collection<UUID> dishIds);

    record DishInfoView(UUID dishId, String dishName, BigDecimal price) {}
}

