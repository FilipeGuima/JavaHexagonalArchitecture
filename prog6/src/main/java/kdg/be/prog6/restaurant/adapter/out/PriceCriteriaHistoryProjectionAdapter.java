package kdg.be.prog6.restaurant.adapter.out;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import kdg.be.prog6.common.events.PriceRangeCriteriaUpdatedEvent;
import kdg.be.prog6.restaurant.port.out.LoadPriceCriteriaHistoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Component
public class PriceCriteriaHistoryProjectionAdapter implements LoadPriceCriteriaHistoryPort {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public PriceCriteriaHistoryProjectionAdapter(JdbcTemplate jdbcTemplate, ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public List<PriceRangeCriteriaUpdatedEvent> loadAllCriteriaHistory() {
        String sql = "SELECT occurred_at, effective_as_of, definitions_json FROM restaurant.price_criteria_history ORDER BY occurred_at";
        return jdbcTemplate.query(sql, (rs, rowNum) -> mapRow(rs));
    }

    private PriceRangeCriteriaUpdatedEvent mapRow(ResultSet rs) throws SQLException {
        LocalDateTime occurredAt = rs.getTimestamp("occurred_at").toLocalDateTime();
        Instant effectiveAsOf = rs.getTimestamp("effective_as_of").toInstant();
        Map<String, PriceRangeCriteriaUpdatedEvent.PriceRangeBoundary> defs = readDefinitions(rs.getString("definitions_json"));
        return new PriceRangeCriteriaUpdatedEvent(occurredAt, effectiveAsOf, defs);
    }

    private Map<String, PriceRangeCriteriaUpdatedEvent.PriceRangeBoundary> readDefinitions(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<Map<String, PriceRangeCriteriaUpdatedEvent.PriceRangeBoundary>>(){});
        } catch (Exception e) { throw new RuntimeException(e); }
    }
}

