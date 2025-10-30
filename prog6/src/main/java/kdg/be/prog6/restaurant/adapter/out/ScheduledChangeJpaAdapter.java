package kdg.be.prog6.restaurant.adapter.out;

import kdg.be.prog6.restaurant.port.out.LoadScheduledChangePort;
import kdg.be.prog6.restaurant.port.out.SaveScheduledChangePort;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class ScheduledChangeJpaAdapter implements SaveScheduledChangePort, LoadScheduledChangePort {

    private final ScheduledChangeBatchRepository repository;

    public ScheduledChangeJpaAdapter(ScheduledChangeBatchRepository repository) {
        this.repository = repository;
    }

    @Override
    public UUID store(SaveScheduledChangePort.ScheduledChangeBatch batch) {
        ScheduledChangeBatchJpaEntity entity = toEntity(batch);
        repository.save(entity);
        return entity.getId();
    }

    @Override
    public List<SaveScheduledChangePort.ScheduledChangeBatch> findDue(Instant now) {
        return repository.findDue(now).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public void markApplied(UUID batchId, Instant appliedAt) {
        var entity = repository.findById(batchId).orElseThrow();
        entity.setStatus(ScheduledChangeBatchJpaEntity.Status.APPLIED);
        entity.setAppliedAt(appliedAt);
        entity.setErrorMessage(null);
        repository.save(entity);
    }

    @Override
    public void markFailed(UUID batchId, String errorMessage) {
        var entity = repository.findById(batchId).orElseThrow();
        entity.setStatus(ScheduledChangeBatchJpaEntity.Status.FAILED);
        entity.setErrorMessage(errorMessage);
        repository.save(entity);
    }

    private ScheduledChangeBatchJpaEntity toEntity(SaveScheduledChangePort.ScheduledChangeBatch batch) {
        ScheduledChangeBatchJpaEntity entity = new ScheduledChangeBatchJpaEntity();
        entity.setId(batch.id());
        entity.setRestaurantId(batch.restaurantId());
        entity.setScheduledAt(batch.scheduledAt());
        entity.setStatus(switch (batch.status()) {
            case PENDING -> ScheduledChangeBatchJpaEntity.Status.PENDING;
            case APPLIED -> ScheduledChangeBatchJpaEntity.Status.APPLIED;
            case FAILED -> ScheduledChangeBatchJpaEntity.Status.FAILED;
        });
        var items = batch.changes().stream().map(c -> {
            ScheduledChangeItemJpaEntity entityItem = new ScheduledChangeItemJpaEntity();
            entityItem.setBatch(entity);
            entityItem.setDishId(c.dishId());
            entityItem.setAction(switch (c.action()) {
                case PUBLISH -> ScheduledChangeItemAction.PUBLISH;
                case UNPUBLISH -> ScheduledChangeItemAction.UNPUBLISH;
            });
            return entityItem;
        }).collect(Collectors.toList());
        entity.setItems(items);
        return entity;
    }

    private SaveScheduledChangePort.ScheduledChangeBatch toDomain(ScheduledChangeBatchJpaEntity entity) {
        var changes = entity.getItems().stream().map(i -> new SaveScheduledChangePort.Change(
                i.getDishId(),
                switch (i.getAction()) {
                    case PUBLISH -> SaveScheduledChangePort.Action.PUBLISH;
                    case UNPUBLISH -> SaveScheduledChangePort.Action.UNPUBLISH;
                }
        )).collect(Collectors.toList());
        return new SaveScheduledChangePort.ScheduledChangeBatch(
                entity.getId(),
                entity.getRestaurantId(),
                entity.getScheduledAt(),
                changes,
                switch (entity.getStatus()) {
                    case PENDING -> SaveScheduledChangePort.Status.PENDING;
                    case APPLIED -> SaveScheduledChangePort.Status.APPLIED;
                    case FAILED -> SaveScheduledChangePort.Status.FAILED;
                }
        );
    }
}
