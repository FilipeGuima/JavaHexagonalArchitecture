package kdg.be.prog6.restaurant.adapter.out;

import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.port.out.LoadRestaurantPort;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Repository
public class RestaurantInMemoryAdapter implements LoadRestaurantPort {

    private final Map<UUID, Restaurant> restaurants = new HashMap<>();

    @Override
    public List<Restaurant> loadAll() {
        return new ArrayList<>(restaurants.values());
    }

    public void save(Restaurant restaurant) {
        restaurants.put(restaurant.getRestaurantId().uuid(), restaurant);
    }
}