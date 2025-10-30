package kdg.be.prog6.platformadmin.port.in;

import kdg.be.prog6.common.events.PriceRangeCriteriaUpdatedEvent;

import java.util.List;


public interface GetPriceCriteriaHistoryQuery {

    List<PriceRangeCriteriaUpdatedEvent> getHistory();
}

