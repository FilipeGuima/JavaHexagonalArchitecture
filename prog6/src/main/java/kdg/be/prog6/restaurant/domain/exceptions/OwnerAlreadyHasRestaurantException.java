package kdg.be.prog6.restaurant.domain.exceptions;

import java.util.UUID;

public class OwnerAlreadyHasRestaurantException extends RuntimeException {
    public OwnerAlreadyHasRestaurantException(UUID ownerId) {
        super(String.format("Owner with ID %s already has a restaurant.", ownerId));
    }
}

