package kdg.be.prog6.restaurant.adapter.out;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "scheduled_change_item", schema = "restaurant")
public class ScheduledChangeItemJpaEntity {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "batch_id")
    private ScheduledChangeBatchJpaEntity batch;

    @Column(nullable = false)
    private UUID dishId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ScheduledChangeItemAction action;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public ScheduledChangeBatchJpaEntity getBatch() { return batch; }
    public void setBatch(ScheduledChangeBatchJpaEntity batch) { this.batch = batch; }
    public UUID getDishId() { return dishId; }
    public void setDishId(UUID dishId) { this.dishId = dishId; }
    public ScheduledChangeItemAction getAction() { return action; }
    public void setAction(ScheduledChangeItemAction action) { this.action = action; }
}
