package kdg.be.prog6.platformadmin.adapter.out;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import kdg.be.prog6.common.events.PriceRangeCriteriaUpdatedEvent;
import kdg.be.prog6.common.port.out.PriceCriteriaSnapshotStore;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Map;

@Component
public class PriceCriteriaSnapshotStoreAdapter implements PriceCriteriaSnapshotStore {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public PriceCriteriaSnapshotStoreAdapter(JdbcTemplate jdbcTemplate, ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public void saveSnapshot(PriceRangeCriteriaUpdatedEvent snapshot) {
        String sql = "INSERT INTO " + "platform" + "." + "platform_snapshots" + " (occurred_at, effective_as_of, definitions_json) VALUES (?, ?, ?::jsonb)";
        jdbcTemplate.update(sql, snapshot.occurredAt(), java.sql.Timestamp.from(snapshot.effectiveAsOf()), writeDefinitions(snapshot.definitions()));
    }

    @Override
    public PriceRangeCriteriaUpdatedEvent loadLatestSnapshot() {
        String sql = "SELECT occurred_at, effective_as_of, definitions_json FROM " + "platform" + "." + "platform_snapshots" + " ORDER BY occurred_at DESC LIMIT 1";
        return jdbcTemplate.query(sql, rs -> rs.next() ? mapRow(rs) : null);
    }

    private PriceRangeCriteriaUpdatedEvent mapRow(ResultSet rs) throws SQLException {
        LocalDateTime occurredAt = rs.getTimestamp("occurred_at").toLocalDateTime();
        Instant effectiveAsOf = rs.getTimestamp("effective_as_of").toInstant();
        Map<String, PriceRangeCriteriaUpdatedEvent.PriceRangeBoundary> definitions = readDefinitions(rs.getString("definitions_json"));
        return new PriceRangeCriteriaUpdatedEvent(occurredAt, effectiveAsOf, definitions);
    }

    private String writeDefinitions(Map<String, PriceRangeCriteriaUpdatedEvent.PriceRangeBoundary> defs) {
        try {
            return objectMapper.writeValueAsString(defs);
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    private Map<String, PriceRangeCriteriaUpdatedEvent.PriceRangeBoundary> readDefinitions(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<>(){ });
        } catch (Exception e) { throw new RuntimeException(e); }
    }
}
