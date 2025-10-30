package kdg.be.prog6.order.adapter.in.security;

import kdg.be.prog6.order.adapter.out.RestaurantInfoProjectionRepository;
import kdg.be.prog6.order.port.out.LoadOrderPort;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component("orderOwnershipSecurity")
public class OrderOwnershipSecurity {

    private final LoadOrderPort loadOrderPort;
    private final RestaurantInfoProjectionRepository restaurantInfoProjectionRepository;

    public OrderOwnershipSecurity(LoadOrderPort loadOrderPort,
                                  RestaurantInfoProjectionRepository restaurantInfoProjectionRepository) {
        this.loadOrderPort = loadOrderPort;
        this.restaurantInfoProjectionRepository = restaurantInfoProjectionRepository;
    }

    public boolean isOwner(UUID principalId, UUID orderId) {
        if (principalId == null || orderId == null) return false;
        return loadOrderPort.loadById(orderId)
                .map(order -> restaurantInfoProjectionRepository.existsByRestaurantIdAndOwnerId(order.getRestaurantId(), principalId))
                .orElse(false);
    }

    public boolean isOwner(String principalName, UUID orderId) {
        if (principalName == null) return false;
        try {
            UUID principalId = UUID.fromString(principalName);
            return isOwner(principalId, orderId);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }
}
