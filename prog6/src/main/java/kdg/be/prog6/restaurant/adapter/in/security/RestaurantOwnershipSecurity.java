package kdg.be.prog6.restaurant.adapter.in.security;

import kdg.be.prog6.restaurant.port.out.LoadRestaurantPort;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component("restaurantOwnershipSecurity")
public class RestaurantOwnershipSecurity {
    private final LoadRestaurantPort loadRestaurantPort;

    public RestaurantOwnershipSecurity(LoadRestaurantPort loadRestaurantPort) {
        this.loadRestaurantPort = loadRestaurantPort;
    }

    public boolean isOwner(UUID principalId, UUID restaurantId) {
        if (principalId == null || restaurantId == null) return false;
        return loadRestaurantPort.loadById(kdg.be.prog6.restaurant.domain.RestaurantId.of(restaurantId))
                .map(r -> r.getOwnerId().equals(principalId))
                .orElse(false);
    }

    public boolean isOwner(String principalName, UUID restaurantId) {
        if (principalName == null) return false;
        try {
            UUID principalId = UUID.fromString(principalName);
            return isOwner(principalId, restaurantId);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }
}
