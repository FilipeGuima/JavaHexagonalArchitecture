package kdg.be.prog6.order.adapter.out;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "dish_availability_projection", schema = "ordering")
public class DishAvailabilityProjectionJpaEntity {

    @Embeddable
    public static class Key implements Serializable {
        @Column(name = "restaurant_id", nullable = false)
        private UUID restaurantId;
        @Column(name = "dish_id", nullable = false)
        private UUID dishId;

        public Key() {}
        public Key(UUID restaurantId, UUID dishId) {
            this.restaurantId = restaurantId;
            this.dishId = dishId;
        }
        public UUID getRestaurantId() { return restaurantId; }
        public UUID getDishId() { return dishId; }
        public void setRestaurantId(UUID restaurantId) { this.restaurantId = restaurantId; }
        public void setDishId(UUID dishId) { this.dishId = dishId; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Key key)) return false;
            return Objects.equals(restaurantId, key.restaurantId) && Objects.equals(dishId, key.dishId);
        }
        @Override
        public int hashCode() { return Objects.hash(restaurantId, dishId); }
    }

    @EmbeddedId
    private Key id;

    @Column(name = "available", nullable = false)
    private boolean available;

    public DishAvailabilityProjectionJpaEntity() {}

    public DishAvailabilityProjectionJpaEntity(UUID restaurantId, UUID dishId, boolean available) {
        this.id = new Key(restaurantId, dishId);
        this.available = available;
    }

    public UUID getRestaurantId() { return id != null ? id.restaurantId : null; }
    public UUID getDishId() { return id != null ? id.dishId : null; }
    public boolean isAvailable() { return available; }

    public void setId(Key id) { this.id = id; }
    public void setAvailable(boolean available) { this.available = available; }
}

