package kdg.be.prog6.restaurant.domain;

import java.util.UUID;

public record OwnerId(UUID uuid) {
    public static OwnerId of(UUID uuid) {
        return new OwnerId(uuid);
    }
}