package kdg.be.prog6.restaurant.adapter.out;

import kdg.be.prog6.restaurant.domain.Owner;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class RestaurantEventPublisher {

    private final ApplicationEventPublisher applicationEventPublisher;

    public RestaurantEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    public void publishEventsFor(Owner owner) {
        owner.getDomainEvents().forEach(applicationEventPublisher::publishEvent);
        owner.getDomainEvents().clear();
    }
}