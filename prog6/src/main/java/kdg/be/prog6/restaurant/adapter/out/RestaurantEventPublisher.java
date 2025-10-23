package kdg.be.prog6.restaurant.adapter.out;

import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.port.out.UpdateRestaurantPort;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class RestaurantEventPublisher implements UpdateRestaurantPort {

    private final ApplicationEventPublisher applicationEventPublisher;

    public RestaurantEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }


    public Restaurant publish(Restaurant restaurant) {
        restaurant.getDomainEvents().forEach(applicationEventPublisher::publishEvent);
        restaurant.getDomainEvents().clear();
        return restaurant;
    }

    @Override
    public Restaurant update(Restaurant restaurant) {
        return publish(restaurant);
    }
}