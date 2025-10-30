package kdg.be.prog6.order.adapter.in;

import kdg.be.prog6.common.events.DishMarkedOutOfStockEvent;
import kdg.be.prog6.common.events.DishPublishedEvent;
import kdg.be.prog6.common.events.DishUnpublishedEvent;
import kdg.be.prog6.order.adapter.out.DishAvailabilityProjectionJpaEntity;
import kdg.be.prog6.order.adapter.out.DishAvailabilityProjectionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
public class DishAvailabilityEventListener {

    private static final Logger log = LoggerFactory.getLogger(DishAvailabilityEventListener.class);

    private final DishAvailabilityProjectionRepository repository;

    public DishAvailabilityEventListener(DishAvailabilityProjectionRepository repository) {
        this.repository = repository;
    }

    @EventListener
    @Transactional
    public void on(DishPublishedEvent event) {
        upsert(event.restaurantId(), event.dishId(), "PUBLISHED", event.dishName());
    }

    @EventListener
    @Transactional
    public void on(DishUnpublishedEvent event) {
        upsert(event.restaurantId(), event.dishId(), "DRAFT", event.dishName());
    }

    @EventListener
    @Transactional
    public void on(DishMarkedOutOfStockEvent event) {
        upsert(event.restaurantId(), event.dishId(), "OUT_OF_STOCK", event.dishName());
    }

    private void upsert(UUID restaurantId, UUID dishId, String status, String dishName) {
        var key = new DishAvailabilityProjectionJpaEntity.Key(restaurantId, dishId);
        var entity = repository.findById(key)
                .orElseGet(() -> new DishAvailabilityProjectionJpaEntity(restaurantId, dishId, status));
        entity.setStatus(status);
        repository.save(entity);
        log.info("[DishAvailabilityEventListener] Upserted dish status: restaurantId={}, dishId={}, name={}, status={}", restaurantId, dishId, dishName, status);
    }
}
