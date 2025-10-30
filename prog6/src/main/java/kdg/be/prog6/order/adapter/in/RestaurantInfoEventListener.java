package kdg.be.prog6.order.adapter.in;

import kdg.be.prog6.common.events.RestaurantOpenedEvent;
import kdg.be.prog6.common.events.RestaurantClosedEvent;
import kdg.be.prog6.common.events.RestaurantReopenedEvent;
import kdg.be.prog6.order.adapter.out.OpeningHourProjectionEmbeddable;
import kdg.be.prog6.order.adapter.out.RestaurantInfoProjectionJpaEntity;
import kdg.be.prog6.order.adapter.out.RestaurantInfoProjectionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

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
        UUID ownerId = event.ownerId();
        String address = null;
        if (event.address() != null) {
            var a = event.address();
            address = String.format("%s %s, %s %s, %s",
                    safe(a.street()), safe(a.number()), safe(a.postalCode()), safe(a.city()), "Belgium");
        }

        Set<OpeningHourProjectionEmbeddable> hours = Set.of();
        if (event.openingHours() != null) {
            hours = event.openingHours().entrySet().stream()
                    .map(e -> new OpeningHourProjectionEmbeddable(
                            e.getKey(),
                            e.getValue().open(),
                            e.getValue().close()
                    ))
                    .collect(Collectors.toSet());
        }

        var entity = new RestaurantInfoProjectionJpaEntity(event.restaurantId(), ownerId, defaultMinutes, true, address, hours);
        repository.save(entity);
        log.info("[RestaurantInfoEventListener] Saved restaurant info projection: restaurantId={}, ownerId={}, defaultPrepMinutes={}, open={}, address={}", event.restaurantId(), ownerId, defaultMinutes, true, address);
    }

    private static String safe(String s) { return s == null ? "" : s; }

    @EventListener
    @Transactional
    public void on(RestaurantClosedEvent event) {
        repository.findById(event.restaurantId()).ifPresent(proj -> {
            proj.setOpen(false);
            repository.save(proj);
            log.info("[RestaurantInfoEventListener] Updated restaurant open status to false for restaurantId={}", event.restaurantId());
        });
    }

    @EventListener
    @Transactional
    public void on(RestaurantReopenedEvent event) {
        repository.findById(event.restaurantId()).ifPresent(proj -> {
            proj.setOpen(true);
            repository.save(proj);
            log.info("[RestaurantInfoEventListener] Updated restaurant open status to true for restaurantId={}", event.restaurantId());
        });
    }
}
