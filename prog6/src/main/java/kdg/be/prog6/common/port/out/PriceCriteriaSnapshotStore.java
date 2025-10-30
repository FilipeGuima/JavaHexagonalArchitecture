package kdg.be.prog6.common.port.out;

import kdg.be.prog6.common.events.PriceRangeCriteriaUpdatedEvent;

public interface PriceCriteriaSnapshotStore {
    void saveSnapshot(PriceRangeCriteriaUpdatedEvent snapshot);
    PriceRangeCriteriaUpdatedEvent loadLatestSnapshot();
}
