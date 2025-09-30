package kdg.be.prog6.restaurant.domain;

import java.util.ArrayList;
import java.util.List;

public class Restaurant {

    private RestaurantId restaurantId;
    private String name;
    private String address;
    private String url;
    private Cuisine cuisine;

    private final List<Object> domainEvents = new ArrayList<>();

    public Restaurant(String address, Cuisine cuisine, String name, String url) {
        this.restaurantId = RestaurantId.create();
        this.address = address;
        this.cuisine = cuisine;
        this.name = name;
        this.url = url;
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
                "restaurantId=" + restaurantId +
                ", address='" + getAddress() + '\'' +
                ", name='" + getName() + '\'' +
                ", url='" + getUrl() + '\'' +
                ", cuisine=" + getCuisine() +
                ", domainEvents=" + getDomainEvents() +
                '}';
    }
}