package kdg.be.prog6.restaurant.adapter.out;

import jakarta.annotation.PostConstruct;
import kdg.be.prog6.restaurant.domain.Owner;
import kdg.be.prog6.restaurant.domain.OwnerId;
import kdg.be.prog6.restaurant.port.out.LoadOwnerPort;
import kdg.be.prog6.restaurant.port.out.SaveOwnerPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import kdg.be.prog6.restaurant.adapter.out.RestaurantEventPublisher;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class OwnerInMemoryAdapter implements LoadOwnerPort, SaveOwnerPort {

    private static final Logger log = LoggerFactory.getLogger(OwnerInMemoryAdapter.class);

    public static final UUID DEFAULT_OWNER_UUID = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");

    private final Map<UUID, Owner> owners = new HashMap<>();
    private final RestaurantInMemoryAdapter restaurantInMemoryAdapter;
    private final RestaurantEventPublisher eventPublisher;


    public OwnerInMemoryAdapter(RestaurantInMemoryAdapter restaurantInMemoryAdapter, RestaurantEventPublisher eventPublisher) {
        this.restaurantInMemoryAdapter = restaurantInMemoryAdapter;
        this.eventPublisher = eventPublisher;
    }

    @PostConstruct
    public void initialize() {
        Owner defaultOwner = new Owner(OwnerId.of(DEFAULT_OWNER_UUID), "owner@test.com", 123456789);
        this.save(defaultOwner);
        log.info("Created default owner with ID: {}", DEFAULT_OWNER_UUID);
    }

    @Override
    public Optional<Owner> loadBy(UUID ownerId) {
        return Optional.ofNullable(this.owners.get(ownerId));
    }

    @Override
    public List<Owner> loadAll() {
        return this.owners.values().stream().collect(Collectors.toList());
    }

    @Override
    public Owner save(Owner owner) {
        this.owners.put(owner.getOwnerId().uuid(), owner);
        if (owner.getRestaurant() != null) {
            this.restaurantInMemoryAdapter.save(owner.getRestaurant());
        }

        this.eventPublisher.publishEventsFor(owner);

        log.info("Saved owner: {}", owner);
        this.owners.values().forEach(o -> log.info("Current state: {}", o));
        return owner;
    }
}