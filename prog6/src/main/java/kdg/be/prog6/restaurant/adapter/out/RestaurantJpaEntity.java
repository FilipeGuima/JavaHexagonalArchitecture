package kdg.be.prog6.restaurant.adapter.out;

import jakarta.persistence.*;
import kdg.be.prog6.restaurant.domain.Cuisine;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "restaurant")
public class RestaurantJpaEntity {
    @Id
    private UUID id;
    private String name;
    private String address;
    private String url;
    @Enumerated(EnumType.STRING)
    private Cuisine cuisine;

    @ElementCollection(fetch = FetchType.EAGER)
    private Map<String, String> openingHours;
    private Duration defaultPreparationTime;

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

    public Map<String, String> getOpeningHours() {
        return openingHours;
    }

    public void setOpeningHours(Map<String, String> openingHours) {
        this.openingHours = openingHours;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}