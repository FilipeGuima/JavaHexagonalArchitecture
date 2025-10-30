package kdg.be.prog6.restaurant.adapter.out;

import jakarta.persistence.*;
import kdg.be.prog6.restaurant.domain.Cuisine;

import java.time.Duration;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "restaurant", schema = "restaurant")
public class RestaurantJpaEntity {
    @Id
    private UUID id;
    private UUID ownerId;
    private String name;
    private String address;
    private String url;
    private String contactEmail;
    @Enumerated(EnumType.STRING)
    private Cuisine cuisine;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "restaurant_opening_hours", joinColumns = @JoinColumn(name = "restaurant_id"), schema = "restaurant")
    private Set<OpeningHourJpaEntity> openingHours;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "restaurant_menu", joinColumns = @JoinColumn(name = "restaurant_id"), schema = "restaurant")
    private Set<DishJpaEntity> menu;

    private Duration defaultPreparationTime;

    private boolean open;

    protected RestaurantJpaEntity() {}

    public RestaurantJpaEntity(
            UUID id,
            UUID ownerId,
            String name,
            String address,
            String url,
            String contactEmail,
            Cuisine cuisine,
            Set<OpeningHourJpaEntity> openingHours,
            Set<DishJpaEntity> menu,
            Duration defaultPreparationTime,
            boolean open
    ) {
        this.id = id;
        this.ownerId = ownerId;
        this.name = name;
        this.address = address;
        this.url = url;
        this.contactEmail = contactEmail;
        this.cuisine = cuisine;
        this.openingHours = openingHours;
        this.menu = menu;
        this.defaultPreparationTime = defaultPreparationTime;
        this.open = open;
    }

    public UUID getOwnerId() { return ownerId; }
    public void setOwnerId(UUID ownerId) { this.ownerId = ownerId; }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Cuisine getCuisine() {
        return cuisine;
    }

    public void setCuisine(Cuisine cuisine) {
        this.cuisine = cuisine;
    }

    public Duration getDefaultPreparationTime() {
        return defaultPreparationTime;
    }

    public void setDefaultPreparationTime(Duration defaultPreparationTime) {
        this.defaultPreparationTime = defaultPreparationTime;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Set<OpeningHourJpaEntity> getOpeningHours() {
        return openingHours;
    }

    public void setOpeningHours(Set<OpeningHourJpaEntity> openingHours) {
        this.openingHours = openingHours;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public Set<DishJpaEntity> getMenu() {
        return this.menu;
    }

    public void setMenu(Set<DishJpaEntity> menu) {
        this.menu = menu;
    }

    public boolean isOpen() { return open; }
    public void setOpen(boolean open) { this.open = open; }

    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }
}