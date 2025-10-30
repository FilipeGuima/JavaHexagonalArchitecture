package kdg.be.prog6.restaurant.adapter.in;

import kdg.be.prog6.common.events.RestaurantOpenedEvent;
import kdg.be.prog6.common.events.DishAddedToDraftsEvent;
import kdg.be.prog6.common.events.DishDraftUpdatedEvent;
import kdg.be.prog6.common.events.DishPublishedEvent;
import kdg.be.prog6.common.events.DishUnpublishedEvent;
import kdg.be.prog6.common.events.DishMarkedOutOfStockEvent;
import kdg.be.prog6.common.events.RestaurantClosedEvent;
import kdg.be.prog6.common.events.RestaurantReopenedEvent;
import kdg.be.prog6.common.events.payload.TimeRangePayload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;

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
            event.openingHours().forEach((DayOfWeek day, TimeRangePayload timeRange) ->
                log.debug("Opening hours for {} -> {} - {}", day, timeRange.open(), timeRange.close())
            );
            log.info("Projected opening hours for restaurant: {}", event.restaurantId());
        }
    }

    @EventListener
    public void on(DishAddedToDraftsEvent event) {
        log.info("Dish added to drafts: restaurant={}, dishId={}, name={}", event.restaurantId(), event.dishId(), event.dishName());
    }

    @EventListener
    public void on(DishDraftUpdatedEvent event) {
        log.info("Dish draft updated: restaurant={}, dishId={}, name={}", event.restaurantId(), event.dishId(), event.dishName());
    }

    @EventListener
    public void on(DishPublishedEvent event) {
        log.info("Dish published: restaurant={}, dishId={}, name={}", event.restaurantId(), event.dishId(), event.dishName());
    }

    @EventListener
    public void on(DishUnpublishedEvent event) {
        log.info("Dish unpublished: restaurant={}, dishId={}, name={}", event.restaurantId(), event.dishId(), event.dishName());
    }

    @EventListener
    public void on(DishMarkedOutOfStockEvent event) {
        log.info("Dish marked OUT_OF_STOCK: restaurant={}, dishId={}, name={}", event.restaurantId(), event.dishId(), event.dishName());
    }

    @EventListener
    public void on(RestaurantClosedEvent event) {
        log.info("Restaurant closed: {}", event.restaurantId());
    }

    @EventListener
    public void on(RestaurantReopenedEvent event) {
        log.info("Restaurant reopened: {}", event.restaurantId());
    }
}