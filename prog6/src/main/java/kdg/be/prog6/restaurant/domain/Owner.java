package kdg.be.prog6.restaurant.domain;

import kdg.be.prog6.common.events.RestaurantOpenedEvent;

import java.util.ArrayList;
import java.util.List;

public class Owner {
    private OwnerId ownerId;
    private int phoneNumber;
    private String email;
    private Restaurant restaurant;

    private final List<Object> domainEvents = new ArrayList<>();

    public Owner(OwnerId ownerId, String email, int phoneNumber) {
        this.ownerId = ownerId;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    public void registerNewRestaurant(Restaurant newRestaurant) {
        if (this.restaurant != null) {
            throw new IllegalStateException("Owner already has a restaurant.");
        }
        this.restaurant = newRestaurant;
        this.domainEvents.add(new RestaurantOpenedEvent(
                this.ownerId.uuid(),
                newRestaurant.getRestaurantId().uuid(),
                newRestaurant.getName()
        ));    }

    public OwnerId getOwnerId() {
        return ownerId;
    }

    public String getEmail() {
        return email;
    }

    public int getPhoneNumber() {
        return phoneNumber;
    }

    public Restaurant getRestaurant() {
        return restaurant;
    }

    public List<Object> getDomainEvents() {
        return domainEvents;
    }

    @Override
    public String toString() {
        return "Owner{" +
                "ownerId=" + ownerId +
                ", email='" + getEmail() + '\'' +
                ", phoneNumber=" + getPhoneNumber() +
                '}';
    }
}