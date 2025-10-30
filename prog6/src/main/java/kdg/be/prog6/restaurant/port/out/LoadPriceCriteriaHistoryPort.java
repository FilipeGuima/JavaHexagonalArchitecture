package kdg.be.prog6.restaurant.port.out;

import kdg.be.prog6.common.events.PriceRangeCriteriaUpdatedEvent;

import java.util.List;

public interface LoadPriceCriteriaHistoryPort {
    List<PriceRangeCriteriaUpdatedEvent> loadAllCriteriaHistory();
}

