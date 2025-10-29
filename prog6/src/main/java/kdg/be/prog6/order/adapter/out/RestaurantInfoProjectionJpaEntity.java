package kdg.be.prog6.order.adapter.out;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "restaurant_info_projection", schema = "ordering")
public class RestaurantInfoProjectionJpaEntity {

    @Id
    @Column(name = "restaurant_id", nullable = false, unique = true)
    private UUID restaurantId;

    @Column(name = "default_prep_minutes", nullable = false)
    private int defaultPreparationMinutes;

    protected RestaurantInfoProjectionJpaEntity() {}

    public RestaurantInfoProjectionJpaEntity(UUID restaurantId, int defaultPreparationMinutes) {
        this.restaurantId = restaurantId;
        this.defaultPreparationMinutes = defaultPreparationMinutes;
    }

    public UUID getRestaurantId() { return restaurantId; }
    public int getDefaultPreparationMinutes() { return defaultPreparationMinutes; }

    public void setRestaurantId(UUID restaurantId) { this.restaurantId = restaurantId; }
    public void setDefaultPreparationMinutes(int defaultPreparationMinutes) { this.defaultPreparationMinutes = defaultPreparationMinutes; }
}

