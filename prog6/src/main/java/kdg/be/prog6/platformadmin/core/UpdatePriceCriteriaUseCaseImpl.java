package kdg.be.prog6.platformadmin.core;

import kdg.be.prog6.common.events.PriceRangeCriteriaUpdatedEvent;
import kdg.be.prog6.platformadmin.port.in.UpdatePriceCriteriaUseCase;
import kdg.be.prog6.platformadmin.port.out.PriceCriteriaEventStore;
import kdg.be.prog6.common.port.out.PriceCriteriaSnapshotStore;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class UpdatePriceCriteriaUseCaseImpl implements UpdatePriceCriteriaUseCase {
    private final PriceCriteriaEventStore eventStore;
    private final PriceCriteriaSnapshotStore snapshotStore;

    public UpdatePriceCriteriaUseCaseImpl(PriceCriteriaEventStore eventStore, PriceCriteriaSnapshotStore snapshotStore) {
        this.eventStore = eventStore;
        this.snapshotStore = snapshotStore;
    }

    @Override
    public void updatePriceCriteria(Command command) {
        command.definitions().forEach((name, range) -> {
            if (range.min() == null || range.max() == null || range.min().compareTo(range.max()) > 0) {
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
    }
}
