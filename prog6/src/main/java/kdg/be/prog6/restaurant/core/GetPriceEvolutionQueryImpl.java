package kdg.be.prog6.restaurant.core;

import kdg.be.prog6.common.events.PriceRangeCriteriaUpdatedEvent;
import kdg.be.prog6.restaurant.port.in.GetPriceEvolutionQuery;
import kdg.be.prog6.restaurant.port.out.LoadPriceCriteriaHistoryPort;
import kdg.be.prog6.restaurant.port.out.LoadPriceHistoryPort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class GetPriceEvolutionQueryImpl implements GetPriceEvolutionQuery {

    private final LoadPriceHistoryPort priceHistoryPort;
    private final LoadPriceCriteriaHistoryPort loadPriceCriteriaHistoryPort;

    public GetPriceEvolutionQueryImpl(LoadPriceHistoryPort priceHistoryPort,
                                      LoadPriceCriteriaHistoryPort loadPriceCriteriaHistoryPort
    ) {
        this.priceHistoryPort = priceHistoryPort;
        this.loadPriceCriteriaHistoryPort = loadPriceCriteriaHistoryPort;
    }

    @Override
    public List<PriceEvolutionDto> getHistory(UUID restaurantId) {
        List<LoadPriceHistoryPort.Entry> prices = priceHistoryPort.loadHistory(restaurantId);

        List<PriceRangeCriteriaUpdatedEvent> allRules = loadPriceCriteriaHistoryPort.loadAllCriteriaHistory();
        allRules.sort(Comparator.comparing(PriceRangeCriteriaUpdatedEvent::effectiveAsOf));

        if (allRules.isEmpty()) {
            return List.of();
        }

        return prices.stream()
                .sorted(Comparator.comparing(LoadPriceHistoryPort.Entry::date))
                .map(entry -> {
                    PriceRangeCriteriaUpdatedEvent rulesForDate = findRulesForDate(entry.date(), allRules);
                    String category = "N/A";
                    if (rulesForDate != null && rulesForDate.definitions() != null) {
                        category = classify(entry.price(), rulesForDate.definitions());
                    }
                    return new PriceEvolutionDto(entry.date(), category);
                })
                .collect(Collectors.toList());
    }

    private PriceRangeCriteriaUpdatedEvent findRulesForDate(LocalDate date, List<PriceRangeCriteriaUpdatedEvent> sortedRules) {
        Instant dateInstant = date.atStartOfDay(ZoneOffset.UTC).toInstant();
        PriceRangeCriteriaUpdatedEvent activeRules = null;
        for (PriceRangeCriteriaUpdatedEvent rule : sortedRules) {
            if (!rule.effectiveAsOf().isAfter(dateInstant)) {
                activeRules = rule;
            } else {
                break;
            }
        }
        return activeRules;
    }

    private String classify(BigDecimal price, Map<String, PriceRangeCriteriaUpdatedEvent.PriceRangeBoundary> definitions) {
        if (price == null || definitions == null || definitions.isEmpty()) return "N/A";
        for (var e : definitions.entrySet()) {
            var b = e.getValue();
            boolean geMin = b.min() == null || price.compareTo(b.min()) >= 0;
            boolean leMax = b.max() == null || price.compareTo(b.max()) <= 0;
            if (geMin && leMax) return e.getKey();
        }
        return "Other";
    }
}