package kdg.be.prog6.restaurant.core;

import kdg.be.prog6.restaurant.adapter.in.response.RestaurantDto;
import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.port.in.FindAllRestaurantsQuery;
import kdg.be.prog6.restaurant.port.out.LoadRestaurantPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FindAllRestaurantsUseCaseImpl implements FindAllRestaurantsQuery {

    private final Logger logger = LoggerFactory.getLogger(FindAllRestaurantsUseCaseImpl.class);

    private final LoadRestaurantPort loadRestaurantPort;

    public FindAllRestaurantsUseCaseImpl(LoadRestaurantPort loadRestaurantPort) {
        this.loadRestaurantPort = loadRestaurantPort;
    }

    @Override
    public List<RestaurantDto> findAll() {
        List<Restaurant> all = this.loadRestaurantPort.loadAllRestaurants();
        logger.info("Fetched {} restaurant(s)", all != null ? all.size() : 0);
        List<Restaurant> safe = all == null ? List.of() : all;
        return safe.stream().map(RestaurantDtoMapper::toDto).toList();
    }
}