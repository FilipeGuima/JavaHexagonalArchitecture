package kdg.be.prog6.restaurant.adapter.in;

import kdg.be.prog6.common.events.RestaurantOpenedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class RestaurantEventListener {

    private static final Logger log = LoggerFactory.getLogger(RestaurantEventListener.class);

    @EventListener
    public void on(RestaurantOpenedEvent event) {
        log.info("RESTAURANT OPENED EVENT RECEIVED: {}", event);
    }
}