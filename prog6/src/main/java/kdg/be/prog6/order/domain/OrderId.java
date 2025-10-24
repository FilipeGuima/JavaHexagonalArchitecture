package kdg.be.prog6.order.domain;

import java.util.UUID;

public record OrderId(UUID uuid) {
    public static OrderId of(UUID uuid) {
        return new OrderId(uuid);
    }

    public static OrderId create() {
        return new OrderId(UUID.randomUUID());
    }
}
