package kdg.be.prog6.order.adapter.in;

import kdg.be.prog6.common.events.DishBecameAvailableEvent;
import kdg.be.prog6.common.events.DishBecameUnavailableEvent;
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
    public void on(DishBecameAvailableEvent event) {
        upsert(event.restaurantId(), event.dishId(), true, event.dishName());
    }

    @EventListener
    @Transactional
    public void on(DishBecameUnavailableEvent event) {
        upsert(event.restaurantId(), event.dishId(), false, event.dishName());
    }

    private void upsert(UUID restaurantId, UUID dishId, boolean available, String dishName) {
        var key = new DishAvailabilityProjectionJpaEntity.Key(restaurantId, dishId);
        var entity = repository.findById(key)
                .orElseGet(() -> new DishAvailabilityProjectionJpaEntity(restaurantId, dishId, available));
        entity.setAvailable(available);
        repository.save(entity);
        log.info("[DishAvailabilityEventListener] {} dish availability: restaurantId={}, dishId={}, name={}, available={}",
                entity.isAvailable() == available ? "Upserted" : "Updated",
                restaurantId, dishId, dishName, available);
    }
}

