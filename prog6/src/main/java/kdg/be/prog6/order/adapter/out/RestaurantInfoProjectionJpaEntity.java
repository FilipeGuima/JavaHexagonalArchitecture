package kdg.be.prog6.order.adapter.out;

import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "restaurant_info_projection", schema = "ordering")
public class RestaurantInfoProjectionJpaEntity {

    @Id
    @Column(name = "restaurant_id", nullable = false, unique = true)
    private UUID restaurantId;

    @Column(name = "owner_id", nullable = false)
    private UUID ownerId;

    @Column(name = "default_prep_minutes", nullable = false)
    private int defaultPreparationMinutes;

    @Column(name = "open", nullable = false)
    private boolean open;

    @Column(name = "address")
    private String address;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "restaurant_info_opening_hours", joinColumns = @JoinColumn(name = "restaurant_id"), schema = "ordering")
    private Set<OpeningHourProjectionEmbeddable> openingHours;

    protected RestaurantInfoProjectionJpaEntity() {}

    public RestaurantInfoProjectionJpaEntity(UUID restaurantId, UUID ownerId, int defaultPreparationMinutes, boolean open) {
        this.restaurantId = restaurantId;
        this.ownerId = ownerId;
        this.defaultPreparationMinutes = defaultPreparationMinutes;
        this.open = open;
    }

    public RestaurantInfoProjectionJpaEntity(UUID restaurantId, UUID ownerId, int defaultPreparationMinutes, boolean open, String address) {
        this(restaurantId, ownerId, defaultPreparationMinutes, open);
        this.address = address;
    }

    public RestaurantInfoProjectionJpaEntity(UUID restaurantId, UUID ownerId, int defaultPreparationMinutes, boolean open, String address, Set<OpeningHourProjectionEmbeddable> openingHours) {
        this(restaurantId, ownerId, defaultPreparationMinutes, open, address);
        this.openingHours = openingHours;
    }

    public UUID getRestaurantId() { return restaurantId; }
    public UUID getOwnerId() { return ownerId; }
    public int getDefaultPreparationMinutes() { return defaultPreparationMinutes; }
    public boolean isOpen() { return open; }
    public String getAddress() { return address; }

    public void setRestaurantId(UUID restaurantId) { this.restaurantId = restaurantId; }
    public void setOwnerId(UUID ownerId) { this.ownerId = ownerId; }
    public void setDefaultPreparationMinutes(int defaultPreparationMinutes) { this.defaultPreparationMinutes = defaultPreparationMinutes; }
    public void setOpen(boolean open) { this.open = open; }
    public void setAddress(String address) { this.address = address; }

    public Set<OpeningHourProjectionEmbeddable> getOpeningHours() { return openingHours; }
    public void setOpeningHours(Set<OpeningHourProjectionEmbeddable> openingHours) { this.openingHours = openingHours; }
}
