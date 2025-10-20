package kdg.be.prog6.restaurant.adapter.in;

import kdg.be.prog6.common.events.RestaurantOpenedEvent;
import kdg.be.prog6.restaurant.domain.TimeRange;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class RestaurantEventListener {

    private static final Logger log = LoggerFactory.getLogger(RestaurantEventListener.class);

    public RestaurantEventListener() {
    }

    @EventListener
    @Transactional
    public void on(RestaurantOpenedEvent event) {
        log.info("RESTAURANT OPENED EVENT RECEIVED: {}", event);

        if (event.openingHours() != null) {
            event.openingHours().forEach((day, timeRange) -> {
                log.debug("Opening hours for {} -> {} - {}", day, timeRange.open(), timeRange.close());
            });
            log.info("Projected opening hours for restaurant: {}", event.restaurantId());
        }
    }
}