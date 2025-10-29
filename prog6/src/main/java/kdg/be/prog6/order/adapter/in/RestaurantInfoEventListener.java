package kdg.be.prog6.order.adapter.in;

import kdg.be.prog6.common.events.RestaurantOpenedEvent;
import kdg.be.prog6.order.adapter.out.RestaurantInfoProjectionJpaEntity;
import kdg.be.prog6.order.adapter.out.RestaurantInfoProjectionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class RestaurantInfoEventListener {

    private static final Logger log = LoggerFactory.getLogger(RestaurantInfoEventListener.class);

    private final RestaurantInfoProjectionRepository repository;

    public RestaurantInfoEventListener(RestaurantInfoProjectionRepository repository) {
        this.repository = repository;
    }

    @EventListener
    @Transactional
    public void on(RestaurantOpenedEvent event) {
        int defaultMinutes = (int) event.defaultPreparationTime().toMinutes();
        var entity = new RestaurantInfoProjectionJpaEntity(event.restaurantId(), defaultMinutes);
        repository.save(entity);
        log.info("[RestaurantInfoEventListener] Saved restaurant info projection: restaurantId={}, defaultPrepMinutes={}",
                event.restaurantId(), defaultMinutes);
    }
}

