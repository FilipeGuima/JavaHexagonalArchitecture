package kdg.be.prog6.restaurant.adapter.in;

import kdg.be.prog6.restaurant.port.in.ApplyDueScheduledChangesUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ScheduledChangeProcessor {

    private static final Logger log = LoggerFactory.getLogger(ScheduledChangeProcessor.class);

    private final ApplyDueScheduledChangesUseCase applyDueScheduledChangesUseCase;

    public ScheduledChangeProcessor(ApplyDueScheduledChangesUseCase applyDueScheduledChangesUseCase) {
        this.applyDueScheduledChangesUseCase = applyDueScheduledChangesUseCase;
    }

    @Scheduled(fixedDelay = 30000)
    public void pollAndApply() {
        log.debug("Running scheduled changes processor");
        applyDueScheduledChangesUseCase.applyDueScheduledChanges();
    }
}
