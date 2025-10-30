package kdg.be.prog6.order.port.out;

import kdg.be.prog6.common.Address;

import java.util.Optional;
import java.util.UUID;

public interface LoadRestaurantAddressPort {
    Optional<Address> findAddress(UUID restaurantId);
}
