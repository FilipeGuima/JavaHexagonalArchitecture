package kdg.be.prog6.order.adapter.out;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "dish_info_projection", schema = "ordering")
public class DishInfoProjectionJpaEntity {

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

    @Column(name = "dish_name", nullable = false)
    private String dishName;

    @Column(name = "price", nullable = false)
    private BigDecimal price;

    protected DishInfoProjectionJpaEntity() {}

    public DishInfoProjectionJpaEntity(UUID restaurantId, UUID dishId, String dishName, BigDecimal price) {
        this.id = new Key(restaurantId, dishId);
        this.dishName = dishName;
        this.price = price;
    }

    public UUID getRestaurantId() { return id != null ? id.restaurantId : null; }
    public UUID getDishId() { return id != null ? id.dishId : null; }
    public String getDishName() { return dishName; }
    public BigDecimal getPrice() { return price; }

    public void setId(Key id) { this.id = id; }
    public void setDishName(String dishName) { this.dishName = dishName; }
    public void setPrice(BigDecimal price) { this.price = price; }
}
