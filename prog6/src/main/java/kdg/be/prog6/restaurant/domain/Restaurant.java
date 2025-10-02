package kdg.be.prog6.restaurant.domain;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Restaurant {

    private RestaurantId restaurantId;
    private String name;
    private String address;
    private String url;
    private Cuisine cuisine;
    private Map<String, String> openingHours;
    private Duration defaultPreparationTime;

    private final List<Object> domainEvents = new ArrayList<>();

    public Restaurant(String address, Cuisine cuisine, String name, String url, Map<String, String> openingHours, Duration defaultPreparationTime) {
        this.restaurantId = RestaurantId.create();
        this.address = address;
        this.cuisine = cuisine;
        this.name = name;
        this.url = url;
        this.openingHours = openingHours;
        this.defaultPreparationTime = defaultPreparationTime;
    }

    public Map<String, String> getOpeningHours() {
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