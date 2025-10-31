package kdg.be.prog6.restaurant.adapter.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import kdg.be.prog6.common.events.PriceRangeCriteriaUpdatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;

@Component
public class PriceCriteriaHistoryEventListener {

    private static final Logger log = LoggerFactory.getLogger(PriceCriteriaHistoryEventListener.class);

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public PriceCriteriaHistoryEventListener(JdbcTemplate jdbcTemplate, ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    @EventListener
    @Transactional
    public void on(PriceRangeCriteriaUpdatedEvent event) {
        try {
            String json = objectMapper.writeValueAsString(event.definitions());
            String sql = "INSERT INTO restaurant." + "price_criteria_history (occurred_at, effective_as_of, definitions_json) VALUES (?, ?, ?::jsonb)";
            jdbcTemplate.update(sql, event.occurredAt(), Timestamp.from(event.effectiveAsOf()), json);
            log.info("[PriceCriteriaHistoryEventListener] projected criteria event at {}, effective {}", event.occurredAt(), event.effectiveAsOf());
        } catch (Exception e) {
            throw new RuntimeException("Failed to project PriceRangeCriteriaUpdatedEvent", e);
        }
    }
}
