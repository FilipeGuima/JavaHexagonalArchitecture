package kdg.be.prog6.platformadmin.core;

import kdg.be.prog6.common.events.PriceRangeCriteriaUpdatedEvent;
import kdg.be.prog6.platformadmin.port.in.GetPriceCriteriaHistoryQuery;
import kdg.be.prog6.platformadmin.port.out.LoadPriceCriteriaPort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GetPriceCriteriaHistoryQueryImpl implements GetPriceCriteriaHistoryQuery {

    private final LoadPriceCriteriaPort loadPriceCriteriaPort;

    public GetPriceCriteriaHistoryQueryImpl(LoadPriceCriteriaPort loadPriceCriteriaPort) {
        this.loadPriceCriteriaPort = loadPriceCriteriaPort;
    }

    @Override
    public List<PriceRangeCriteriaUpdatedEvent> getHistory() {
        return loadPriceCriteriaPort.loadAllCriteriaHistory();
    }
}

