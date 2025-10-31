package kdg.be.prog6.platformadmin.adapter.out;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import kdg.be.prog6.common.events.PriceRangeCriteriaUpdatedEvent;
import kdg.be.prog6.platformadmin.port.out.LoadPriceCriteriaPort;
import kdg.be.prog6.platformadmin.port.out.PriceCriteriaEventStore;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Component
public class PriceCriteriaEventStoreAdapter implements PriceCriteriaEventStore, LoadPriceCriteriaPort {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public PriceCriteriaEventStoreAdapter(JdbcTemplate jdbcTemplate, ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public void saveEvent(PriceRangeCriteriaUpdatedEvent event) {
        String sql = "INSERT INTO " + "platform" + "." + "platform_events" + " (occurred_at, effective_as_of, definitions_json) VALUES (?, ?, ?::jsonb)";
        jdbcTemplate.update(sql, event.occurredAt(), Timestamp.from(event.effectiveAsOf()), writeDefinitions(event.definitions()));
    }

    @Override
    public List<PriceRangeCriteriaUpdatedEvent> loadEventStream() {
        String sql = "SELECT occurred_at, effective_as_of, definitions_json FROM " + "platform" + "." + "platform_events" + " ORDER BY occurred_at";
        return jdbcTemplate.query(sql, (rs, rowNum) -> mapRow(rs));
    }

    @Override
    public List<PriceRangeCriteriaUpdatedEvent> loadAllCriteriaHistory() {
        return loadEventStream();
    }

    private PriceRangeCriteriaUpdatedEvent mapRow(ResultSet rs) throws SQLException {
        LocalDateTime occurred = rs.getTimestamp("occurred_at").toLocalDateTime();
        Instant effective = rs.getTimestamp("effective_as_of").toInstant();
        Map<String, PriceRangeCriteriaUpdatedEvent.PriceRangeBoundary> defs = readDefinitions(rs.getString("definitions_json"));
        return new PriceRangeCriteriaUpdatedEvent(occurred, effective, defs);
    }

    private String writeDefinitions(Map<String, PriceRangeCriteriaUpdatedEvent.PriceRangeBoundary> defs) {
        try {
            return objectMapper.writeValueAsString(defs);
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    private Map<String, PriceRangeCriteriaUpdatedEvent.PriceRangeBoundary> readDefinitions(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<>(){} ) ;
        } catch (Exception e) { throw new RuntimeException(e); }
    }
}
