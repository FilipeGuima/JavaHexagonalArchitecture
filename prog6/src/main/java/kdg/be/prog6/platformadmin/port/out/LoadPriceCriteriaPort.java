package kdg.be.prog6.platformadmin.port.out;

import kdg.be.prog6.common.events.PriceRangeCriteriaUpdatedEvent;

import java.util.List;

public interface LoadPriceCriteriaPort {
    List<PriceRangeCriteriaUpdatedEvent> loadAllCriteriaHistory();
}

