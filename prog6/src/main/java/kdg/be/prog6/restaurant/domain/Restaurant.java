package kdg.be.prog6.restaurant.domain;

import java.util.ArrayList;
import java.util.List;

public class Restaurant {

    private String name;
    private String address;
    private Dish dish;
    private String url;
    private Cuisine cuisine;

    private final List<Object> domainEvents = new ArrayList<>();

    public Restaurant(String address, Cuisine cuisine, Dish dish, String name, String url) {
        this.address = address;
        this.cuisine = cuisine;
        this.dish = dish;
        this.name = name;
        this.url = url;
    }

    public String getAddress() {
        return address;
    }

    public Cuisine getCuisine() {
        return cuisine;
    }

    public Dish getDish() {
        return dish;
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
                ", name='" + getName() + '\'' +
                ", dish=" + getDish() +
                ", url='" + getUrl() + '\'' +
                ", cuisine=" + getCuisine() +
                ", domainEvents=" + getDomainEvents() +
                '}';
    }
}
