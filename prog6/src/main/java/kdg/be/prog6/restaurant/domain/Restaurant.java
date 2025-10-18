package kdg.be.prog6.restaurant.domain;

import java.time.DayOfWeek;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class Restaurant {

    private RestaurantId restaurantId;
    private UUID ownerId;
    private String name;
    private String address;
    private String url;
    private Cuisine cuisine;
    private Map<DayOfWeek, TimeRange> openingHours;
    private Duration defaultPreparationTime;

    private final List<Object> domainEvents = new ArrayList<>();

    public Restaurant(UUID ownerId, String address, Cuisine cuisine, String name, String url, Map<DayOfWeek, TimeRange> openingHours, Duration defaultPreparationTime) {
        this.restaurantId = RestaurantId.create();
        this.ownerId = ownerId;
        this.address = address;
        this.cuisine = cuisine;
        this.name = name;
        this.url = url;
        this.openingHours = openingHours;
        this.defaultPreparationTime = defaultPreparationTime;
    }

    public Map<DayOfWeek, TimeRange> getOpeningHours() {
        return openingHours;
    }

    public Duration getDefaultPreparationTime() {
        return defaultPreparationTime;
    }

    public RestaurantId getRestaurantId() {
        return restaurantId;
    }

    public String getAddress() {
        return address;
    }

    public Cuisine getCuisine() {
        return cuisine;
    }

    public List<Object> getDomainEvents() {
        return domainEvents;
    }

    public String getName() {
        return name;
    }

    public String getUrl() {
        return url;
    }


    @Override
    public String toString() {
        return "Restaurant{" +
                "address='" + getAddress() + '\'' +
                ", restaurantId=" + getRestaurantId() +
                ", name='" + getName() + '\'' +
                ", url='" + getUrl() + '\'' +
                ", cuisine=" + getCuisine() +
                ", openingHours=" + getOpeningHours() +
                ", domainEvents=" + getDomainEvents() +
                '}';
    }
}