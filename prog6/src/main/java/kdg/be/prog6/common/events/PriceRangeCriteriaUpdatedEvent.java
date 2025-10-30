package kdg.be.prog6.common.events;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Map;

public record PriceRangeCriteriaUpdatedEvent(
        LocalDateTime occurredAt,
        Instant effectiveAsOf,
        Map<String, PriceRangeBoundary> definitions
) implements DomainEvent {

    public record PriceRangeBoundary(BigDecimal min, BigDecimal max) {}

    public PriceRangeCriteriaUpdatedEvent(Instant effectiveAsOf, Map<String, PriceRangeBoundary> definitions) {
        this(LocalDateTime.now(), effectiveAsOf, definitions);
    }
}

