package kdg.be.prog6.restaurant.domain;

import java.io.Serializable;
import java.util.UUID;

public record DishId(UUID uuid) implements Serializable {
    public static DishId create() {
        return new DishId(UUID.randomUUID());
    }

    public static DishId of(UUID uuid) {
        return new DishId(uuid);
    }
}