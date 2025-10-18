package kdg.be.prog6.restaurant.domain;

import java.util.UUID;

public record OwnerId(UUID uuid) {

    public static final OwnerId DEFAULT_OWNER = OwnerId.of(UUID.fromString("123e4567-e89b-12d3-a456-426614174000"));

    public static OwnerId of(UUID uuid) {
        return new OwnerId(uuid);
    }
}