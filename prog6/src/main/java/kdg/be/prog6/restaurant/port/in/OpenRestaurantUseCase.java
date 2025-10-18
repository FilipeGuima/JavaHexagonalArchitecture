package kdg.be.prog6.restaurant.port.in;

import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.domain.exceptions.OwnerNotFoundException;

public interface OpenRestaurantUseCase {
    Restaurant openRestaurant(OpenRestaurantCommand command) throws OwnerNotFoundException; // Add throws clause
}