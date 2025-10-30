package kdg.be.prog6.platformadmin.port.in;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

public interface UpdatePriceCriteriaUseCase {

    void updatePriceCriteria(Command command);

    record Command(
            Instant effectiveAsOf,
            Map<String, Range> definitions
    ) {}

    record Range(BigDecimal min, BigDecimal max) {}
}