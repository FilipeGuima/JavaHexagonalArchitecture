package kdg.be.prog6.restaurant.core;

import kdg.be.prog6.restaurant.adapter.in.response.OwnerRestaurantDto;
import kdg.be.prog6.restaurant.port.in.FindOwnerRestaurantByOwnerIdQuery;
import kdg.be.prog6.restaurant.port.out.LoadRestaurantPort;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class FindOwnerRestaurantByOwnerIdQueryImpl implements FindOwnerRestaurantByOwnerIdQuery {

    private final LoadRestaurantPort loadRestaurantPort;

    public FindOwnerRestaurantByOwnerIdQueryImpl(LoadRestaurantPort loadRestaurantPort) {
        this.loadRestaurantPort = loadRestaurantPort;
    }

    @Override
    public Optional<OwnerRestaurantDto> findByOwnerId(UUID ownerId) {
        return loadRestaurantPort.loadByOwnerId(ownerId)
                .map(OwnerRestaurantDtoMapper::toDto);
    }
}

