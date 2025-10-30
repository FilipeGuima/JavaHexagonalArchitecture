package kdg.be.prog6.order.adapter.in;

import kdg.be.prog6.common.events.DishAddedToDraftsEvent;
import kdg.be.prog6.common.events.DishDraftUpdatedEvent;
import kdg.be.prog6.common.events.DishPublishedEvent;
import kdg.be.prog6.order.adapter.out.DishInfoProjectionJpaEntity;
import kdg.be.prog6.order.adapter.out.DishInfoProjectionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Component
public class DishInfoEventListener {

    private static final Logger log = LoggerFactory.getLogger(DishInfoEventListener.class);

    private final DishInfoProjectionRepository repository;

    public DishInfoEventListener(DishInfoProjectionRepository repository) {
        this.repository = repository;
    }

    @EventListener
    @Transactional
    public void on(DishAddedToDraftsEvent event) {
        log.info("[DishInfoEventListener] Dish added, upserting info: {} {}", event.dishName(), event.price());
        upsert(event.restaurantId(), event.dishId(), event.dishName(), event.price());
    }

    @EventListener
    @Transactional
    public void on(DishDraftUpdatedEvent event) {
        log.info("[DishInfoEventListener] Dish updated, upserting info: {} {}", event.dishName(), event.price());
        upsert(event.restaurantId(), event.dishId(), event.dishName(), event.price());
    }

    @EventListener
    @Transactional
    public void on(DishPublishedEvent event) {
        log.info("[DishInfoEventListener] Dish published, upserting info: {} {}", event.dishName(), event.price());
        upsert(event.restaurantId(), event.dishId(), event.dishName(), event.price());
    }


    private void upsert(UUID restaurantId, UUID dishId, String dishName, BigDecimal price) {
        var key = new DishInfoProjectionJpaEntity.Key(restaurantId, dishId);
        var entity = repository.findById(key)
                .orElseGet(() -> new DishInfoProjectionJpaEntity(restaurantId, dishId, dishName, price));

        entity.setDishName(dishName);
        entity.setPrice(price);

        repository.save(entity);
    }
}