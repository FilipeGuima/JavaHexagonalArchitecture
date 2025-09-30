package kdg.be.prog6.restaurant.port.out;

import kdg.be.prog6.restaurant.domain.Owner;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadOwnerPort {
    Optional<Owner> loadBy(UUID owner);

    List<Owner> loadAll();
}
