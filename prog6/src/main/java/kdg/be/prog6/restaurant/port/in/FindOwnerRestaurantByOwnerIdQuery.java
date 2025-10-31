package kdg.be.prog6.restaurant.port.in;

import kdg.be.prog6.restaurant.adapter.in.response.OwnerRestaurantDto;

import java.util.Optional;
import java.util.UUID;

public interface FindOwnerRestaurantByOwnerIdQuery {
    Optional<OwnerRestaurantDto> findByOwnerId(UUID ownerId);
}

