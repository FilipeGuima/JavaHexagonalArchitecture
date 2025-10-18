package kdg.be.prog6.restaurant.core;

import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.port.in.FindAllRestaurantsPort;
import kdg.be.prog6.restaurant.port.out.LoadRestaurantPort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FindAllRestaurantsUseCaseImpl implements FindAllRestaurantsPort {

    private final LoadRestaurantPort loadRestaurantPort;

    public FindAllRestaurantsUseCaseImpl(LoadRestaurantPort loadRestaurantPort) {
        this.loadRestaurantPort = loadRestaurantPort;
    }

    @Override
    public List<Restaurant> findAll() {
        return this.loadRestaurantPort.loadAllRestaurants();
    }
}