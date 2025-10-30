package kdg.be.prog6.order.adapter.out;

import kdg.be.prog6.order.port.out.LoadRestaurantAddressPort;
import kdg.be.prog6.common.Address;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class RestaurantAddressAdapter implements LoadRestaurantAddressPort {

    private final RestaurantInfoProjectionRepository repository;

    public RestaurantAddressAdapter(RestaurantInfoProjectionRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Address> findAddress(UUID restaurantId) {
        return repository.findByRestaurantId(restaurantId)
                .map(RestaurantInfoProjectionJpaEntity::getAddress)
                .map(RestaurantAddressAdapter::parseAddressString);
    }

    private static Address parseAddressString(String s) {
        if (s == null || s.isBlank()) return null;
        try {
            String[] parts = s.split(",");
            String streetPart = parts.length > 0 ? parts[0].trim() : "";
            String cityPart = parts.length > 1 ? parts[1].trim() : "";
            String country = parts.length > 2 ? parts[2].trim() : null;

            String street = streetPart;
            String houseNumber = null;
            int lastSpace = streetPart.lastIndexOf(' ');
            if (lastSpace > 0) {
                street = streetPart.substring(0, lastSpace).trim();
                houseNumber = streetPart.substring(lastSpace + 1).trim();
            }

            String postalCode = null;
            String city = null;
            if (!cityPart.isEmpty()) {
                String[] cp = cityPart.split(" ", 2);
                if (cp.length == 2) {
                    postalCode = cp[0].trim();
                    city = cp[1].trim();
                } else {
                    city = cityPart;
                }
            }
            return new Address(street, houseNumber, postalCode, city, country);
        } catch (Exception e) {
            return new Address(s, null, null, null, null);
        }
    }
}
