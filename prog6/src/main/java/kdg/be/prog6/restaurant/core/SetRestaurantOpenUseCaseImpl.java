package kdg.be.prog6.restaurant.core;

import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.domain.RestaurantId;
import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;
import kdg.be.prog6.restaurant.port.in.SetRestaurantOpenCommand;
import kdg.be.prog6.restaurant.port.in.SetRestaurantOpenUseCase;
import kdg.be.prog6.restaurant.port.out.LoadRestaurantPort;
import kdg.be.prog6.restaurant.port.out.UpdateRestaurantPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SetRestaurantOpenUseCaseImpl implements SetRestaurantOpenUseCase {

    private final LoadRestaurantPort loadRestaurantPort;
    private final List<UpdateRestaurantPort> updateRestaurantPorts;

    public SetRestaurantOpenUseCaseImpl(LoadRestaurantPort loadRestaurantPort, List<UpdateRestaurantPort> updateRestaurantPorts) {
        this.loadRestaurantPort = loadRestaurantPort;
        this.updateRestaurantPorts = updateRestaurantPorts;
    }

    @Override
    @Transactional
    public Restaurant setRestaurantOpen(SetRestaurantOpenCommand command) throws RestaurantNotFoundException {
        RestaurantId restaurantId = RestaurantId.of(command.restaurantId());
        Restaurant restaurant = loadRestaurantPort.loadById(restaurantId)
                .orElseThrow(() -> RestaurantId.notFound(restaurantId));

        if (command.open()) {
            restaurant.openRestaurant();
        } else {
            restaurant.closeRestaurant();
        }

        updateRestaurantPorts.forEach(port -> port.update(restaurant));

        return restaurant;
    }
}

