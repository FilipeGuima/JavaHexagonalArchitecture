package kdg.be.prog6.restaurant.domain;

import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;

import java.util.UUID;

public record RestaurantId(UUID uuid) {
    public static RestaurantId of(UUID uuid) {
        return new RestaurantId(uuid);
    }

    public static RestaurantId create() {
        return new RestaurantId(UUID.randomUUID());
    }

    public static RestaurantNotFoundException notFound(RestaurantId restaurantId) {
        return new RestaurantNotFoundException(
                String.format("Restaurant with ID %s was not found", restaurantId.uuid().toString())
        );
    }

    public static RestaurantNotFoundException notFoundByOwner(UUID ownerId) {
        return new RestaurantNotFoundException(
                String.format("Restaurant for owner %s was not found", ownerId.toString())
        );
    }
}