package kdg.be.prog6.restaurant.adapter.in;

import kdg.be.prog6.common.events.RestaurantAveragePriceUpdatedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Component
public class RestaurantPriceHistoryProjection {

    private final JdbcTemplate jdbcTemplate;

    public RestaurantPriceHistoryProjection(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @EventListener
    @Transactional
    public void on(RestaurantAveragePriceUpdatedEvent event) {
        String sql = "INSERT INTO restaurant.restaurant_price_history (id, restaurant_id, date, average_price) VALUES (?, ?, ?, ?)";
        jdbcTemplate.update(sql,
                UUID.randomUUID(),
                event.restaurantId(),
                LocalDate.now(),
                event.newAveragePrice());
    }
}

