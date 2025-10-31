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
    @Column(name = "street")
    private String street;
    @Column(name = "house_number")
    private String houseNumber;
    @Column(name = "postal_code")
    private String postalCode;
    @Column(name = "city")
    private String city;
    @Column(name = "country")
    private String country;

    @Column(name = "latitude")
    private Double latitude;
    @Column(name = "longitude")
    private Double longitude;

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
            String street,
            String houseNumber,
            String postalCode,
            String city,
            String country,
            Double latitude,
            Double longitude,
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
        this.street = street;
        this.houseNumber = houseNumber;
        this.postalCode = postalCode;
        this.city = city;
        this.country = country;
        this.latitude = latitude;
        this.longitude = longitude;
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

    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }
    public String getHouseNumber() { return houseNumber; }
    public void setHouseNumber(String houseNumber) { this.houseNumber = houseNumber; }
    public String getPostalCode() { return postalCode; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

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