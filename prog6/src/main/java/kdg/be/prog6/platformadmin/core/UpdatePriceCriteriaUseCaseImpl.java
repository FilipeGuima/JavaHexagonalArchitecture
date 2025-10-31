package kdg.be.prog6.platformadmin.core;

import kdg.be.prog6.common.events.PriceRangeCriteriaUpdatedEvent;
import kdg.be.prog6.platformadmin.port.in.UpdatePriceCriteriaUseCase;
import kdg.be.prog6.platformadmin.port.out.PriceCriteriaEventStore;
import kdg.be.prog6.common.port.out.PriceCriteriaSnapshotStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class UpdatePriceCriteriaUseCaseImpl implements UpdatePriceCriteriaUseCase {
    private static final Logger log = LoggerFactory.getLogger(UpdatePriceCriteriaUseCaseImpl.class);
    private final PriceCriteriaEventStore eventStore;
    private final PriceCriteriaSnapshotStore snapshotStore;
    private final ApplicationEventPublisher eventPublisher;

    public UpdatePriceCriteriaUseCaseImpl(PriceCriteriaEventStore eventStore, PriceCriteriaSnapshotStore snapshotStore, ApplicationEventPublisher eventPublisher) {
        this.eventStore = eventStore;
        this.snapshotStore = snapshotStore;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public void updatePriceCriteria(Command command) {
        command.definitions().forEach((name, range) -> {
            if (range.min() == null || range.max() == null || range.min().compareTo(range.max()) > 0) {
                log.warn("Rejecting invalid price range for '{}': min={}, max={}", name, range.min(), range.max());
                throw new IllegalArgumentException("Invalid range for " + name);
            }
        });

        var definitions = command.definitions().entrySet().stream()
                .collect(Collectors.toMap(
                        e -> e.getKey(),
                        e -> new PriceRangeCriteriaUpdatedEvent.PriceRangeBoundary(
                                e.getValue().min(), e.getValue().max()
                        )
                ));

        var event = new PriceRangeCriteriaUpdatedEvent(
                command.effectiveAsOf(),
                definitions
        );

        eventStore.saveEvent(event);
        snapshotStore.saveSnapshot(event);
        eventPublisher.publishEvent(event);
        log.info("Updated price criteria ({} definitions), effectiveAsOf={}", definitions.size(), command.effectiveAsOf());
    }
}
