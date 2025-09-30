package kdg.be.prog6.restaurant.adapter.out;

import kdg.be.prog6.restaurant.domain.Owner;
import kdg.be.prog6.restaurant.port.out.LoadOwnerPort;
import kdg.be.prog6.restaurant.port.out.SaveOwnerPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
public class OwnerInMemoryAdapter implements LoadOwnerPort, SaveOwnerPort {

    private static final Logger log = LoggerFactory.getLogger(OwnerInMemoryAdapter.class);

    private final Map<UUID, Owner> owners = new HashMap<>();

    @Override
    public Optional<Owner> loadBy(UUID ownerId) {
        return Optional.ofNullable(this.owners.get(ownerId));
    }

    @Override
    public List<Owner> loadAll() {
        return this.owners.values().stream().toList();
    }

    @Override
    public Owner save(Owner owner) {
        this.owners.put(owner.getOwnerId().uuid(), owner);
        log.info("Saved owner: {}", owner);
        this.owners.values().forEach(o -> log.info("Current state: {}", o));
        return owner;
    }
}