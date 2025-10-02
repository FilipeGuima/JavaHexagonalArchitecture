package kdg.be.prog6.restaurant.adapter.out;

import kdg.be.prog6.restaurant.domain.Owner;
import kdg.be.prog6.restaurant.domain.OwnerId;
import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.domain.RestaurantId;
import kdg.be.prog6.restaurant.port.out.LoadOwnerPort;
import kdg.be.prog6.restaurant.port.out.LoadRestaurantPort;
import kdg.be.prog6.restaurant.port.out.SaveOwnerPort;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class RestaurantJpaAdapter implements LoadOwnerPort, SaveOwnerPort, LoadRestaurantPort {

    private final OwnerJpaRepository ownerRepository;
    private final RestaurantJpaRepository restaurantRepository;
    private final RestaurantEventPublisher eventPublisher;

    public RestaurantJpaAdapter(OwnerJpaRepository ownerRepository, RestaurantJpaRepository restaurantRepository, RestaurantEventPublisher eventPublisher) {
        this.ownerRepository = ownerRepository;
        this.restaurantRepository = restaurantRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public Optional<Owner> loadBy(UUID ownerId) {
        return ownerRepository.findById(ownerId)
                .map(entity -> new Owner(OwnerId.of(entity.getId())));
    }

    @Override
    public List<Owner> loadAll() {
        return ownerRepository.findAll().stream().map(this::mapToOwnerDomainEntity).collect(Collectors.toList());
    }

    @Override
    public List<Restaurant> loadAllRestaurants() {
        return restaurantRepository.findAll().stream().map(this::mapToRestaurantDomainEntity).collect(Collectors.toList());
    }

    @Override
    public Owner save(Owner owner) {
        OwnerJpaEntity ownerEntity = mapToOwnerJpaEntity(owner);
        ownerRepository.save(ownerEntity);
        eventPublisher.publishEventsFor(owner);
        return owner;
    }

}