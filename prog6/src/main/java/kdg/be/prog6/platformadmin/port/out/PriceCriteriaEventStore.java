package kdg.be.prog6.platformadmin.port.out;

import kdg.be.prog6.common.events.PriceRangeCriteriaUpdatedEvent;

import java.util.List;

public interface PriceCriteriaEventStore {
    void saveEvent(PriceRangeCriteriaUpdatedEvent event);
    List<PriceRangeCriteriaUpdatedEvent> loadEventStream();
}

