package kdg.be.prog6.restaurant.domain;

import kdg.be.prog6.common.events.DomainEvent;
import kdg.be.prog6.common.events.RestaurantOpenedEvent;
import kdg.be.prog6.common.TimeRange;
import kdg.be.prog6.restaurant.domain.exceptions.DishNameNotUniqueException;
import kdg.be.prog6.restaurant.domain.exceptions.TooManyPublishedDishesException;
import kdg.be.prog6.common.events.DishAddedToDraftsEvent;
import kdg.be.prog6.common.events.DishDraftUpdatedEvent;
import kdg.be.prog6.common.events.DishPublishedEvent;
import kdg.be.prog6.common.events.DishUnpublishedEvent;
import kdg.be.prog6.common.events.DishOutOfStockEvent;
import kdg.be.prog6.common.events.DishBackInStockEvent;
import kdg.be.prog6.common.events.RestaurantClosedEvent;
import kdg.be.prog6.common.events.RestaurantReopenedEvent;
import kdg.be.prog6.restaurant.domain.exceptions.DishNotFoundException;
import kdg.be.prog6.restaurant.domain.exceptions.InvalidDishStatusTransitionException;

import java.time.DayOfWeek;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class Restaurant {

    private static final int MAX_PUBLISHED_DISHES = 10;

    private RestaurantId restaurantId;
    private UUID ownerId;
    private String name;
    private String address;
    private String url;
    private Cuisine cuisine;
    private Map<DayOfWeek, TimeRange> openingHours;
    private Duration defaultPreparationTime;

    private final List<DomainEvent> domainEvents = new ArrayList<>();

    private List<Dish> menu = new ArrayList<>();

    private boolean open;

    public static Restaurant create(UUID ownerId, String address, Cuisine cuisine, String name, String url, Map<DayOfWeek, TimeRange> openingHours, Duration defaultPreparationTime) {
        return new Restaurant(ownerId, address, cuisine, name, url, openingHours, defaultPreparationTime);
    }

    public static Restaurant rehydrate(RestaurantId restaurantId, UUID ownerId, String name, String address, String url, Cuisine cuisine, Map<DayOfWeek, TimeRange> openingHours, Duration defaultPreparationTime, List<Dish> menu, boolean open) {
        return new Restaurant(restaurantId, ownerId, name, address, url, cuisine, openingHours, defaultPreparationTime, menu, open);
    }

    private Restaurant(UUID ownerId, String address, Cuisine cuisine, String name, String url, Map<DayOfWeek, TimeRange> openingHours, Duration defaultPreparationTime) {
        this.restaurantId = RestaurantId.create();
        this.ownerId = ownerId;
        this.name = name;
        this.address = address;
        this.url = url;
        this.cuisine = cuisine;
        this.openingHours = openingHours;
        this.defaultPreparationTime = defaultPreparationTime;
        this.menu = new ArrayList<>();
        this.open = true;

        this.domainEvents.add(new RestaurantOpenedEvent(
                this.ownerId, this.restaurantId.uuid(), this.name,
                this.openingHours
        ));
    }

    public Restaurant(RestaurantId restaurantId, UUID ownerId, String name, String address, String url, Cuisine cuisine, Map<DayOfWeek, TimeRange> openingHours, Duration defaultPreparationTime, List<Dish> menu, boolean open) {
        this.restaurantId = restaurantId;
        this.ownerId = ownerId;
        this.name = name;
        this.address = address;
        this.url = url;
        this.cuisine = cuisine;
        this.openingHours = openingHours;
        this.defaultPreparationTime = defaultPreparationTime;
        this.menu = menu != null ? menu : new ArrayList<>();
        this.open = open;
    }

    public void addDishToMenu(Dish newDish) {
        if (this.menu.stream().anyMatch(dish -> dish.getDishName().equalsIgnoreCase(newDish.getDishName()))) {
            throw new DishNameNotUniqueException("A dish with the name '" + newDish.getDishName() + "' already exists.");
        }

        this.menu.add(newDish);

        this.domainEvents.add(new DishAddedToDraftsEvent(
                this.restaurantId.uuid(), newDish.getDishId().uuid(), newDish.getDishName()
        ));
    }

    public void updateDraftDish(DishId dishId, Dish updatedDish) {
        Dish existingDish = this.menu.stream()
                .filter(d -> d.getDishId().equals(dishId))
                .findFirst()
                .orElseThrow(() -> new DishNotFoundException("Dish with ID " + dishId.uuid() + " not found in menu."));

        if (existingDish.getStatus() != DishStatus.DRAFT) {
            throw new InvalidDishStatusTransitionException("Cannot edit a dish that is not in DRAFT status.");
        }

        if (!existingDish.getDishName().equalsIgnoreCase(updatedDish.getDishName())) {
            boolean nameExists = this.menu.stream()
                    .anyMatch(d -> d.getDishName().equalsIgnoreCase(updatedDish.getDishName()));
            if (nameExists) {
                throw new DishNameNotUniqueException("A dish with the name '" + updatedDish.getDishName() + "' already exists.");
            }
        }

        this.menu.remove(existingDish);
        this.menu.add(updatedDish);

        this.domainEvents.add(new DishDraftUpdatedEvent(
                this.restaurantId.uuid(), updatedDish.getDishId().uuid(), updatedDish.getDishName()
        ));
    }

    public void publishDish(DishId dishIdToPublish) {
        Dish dish = this.menu.stream()
                .filter(d -> d.getDishId().equals(dishIdToPublish))
                .findFirst()
                .orElseThrow(() -> new DishNotFoundException("Dish with ID " + dishIdToPublish.uuid() + " not found in menu."));

        if (dish.getStatus() == DishStatus.PUBLISHED) {
            return;
        }

        long currentlyPublishedCount = this.menu.stream()
                .filter(d -> d.getStatus() == DishStatus.PUBLISHED)
                .count();

        if (currentlyPublishedCount >= MAX_PUBLISHED_DISHES) {
            throw new TooManyPublishedDishesException("Cannot publish dish. A restaurant can have at most " + MAX_PUBLISHED_DISHES + " published dishes.");
        }

        dish.setStatus(DishStatus.PUBLISHED);

        this.domainEvents.add(new DishPublishedEvent(
                this.restaurantId.uuid(), dish.getDishId().uuid(), dish.getDishName()
        ));
    }

    public void unpublishDish(DishId dishIdToUnpublish) {
        Dish dish = this.menu.stream()
                .filter(d -> d.getDishId().equals(dishIdToUnpublish))
                .findFirst()
                .orElseThrow(() -> new DishNotFoundException("Dish with ID " + dishIdToUnpublish.uuid() + " not found in menu."));

        if (dish.getStatus() != DishStatus.PUBLISHED) {
            return;
        }

        dish.setStatus(DishStatus.DRAFT);

        this.domainEvents.add(new DishUnpublishedEvent(
                this.restaurantId.uuid(), dish.getDishId().uuid(), dish.getDishName()
        ));
    }

    public void markOutOfStock(DishId dishId) {
        Dish dish = this.menu.stream()
                .filter(d -> d.getDishId().equals(dishId))
                .findFirst()
                .orElseThrow(() -> new DishNotFoundException("Dish with ID " + dishId.uuid() + " not found in menu."));

        if (dish.getStatus() == DishStatus.OUT_OF_STOCK) {
            return;
        }

        dish.setStatus(DishStatus.OUT_OF_STOCK);

        this.domainEvents.add(new DishOutOfStockEvent(
                this.restaurantId.uuid(), dish.getDishId().uuid(), dish.getDishName()
        ));
    }

    public void markBackInStock(DishId dishId) {
        Dish dish = this.menu.stream()
                .filter(d -> d.getDishId().equals(dishId))
                .findFirst()
                .orElseThrow(() -> new DishNotFoundException("Dish with ID " + dishId.uuid() + " not found in menu."));

        if (dish.getStatus() != DishStatus.OUT_OF_STOCK) {
            return;
        }

        long currentlyPublishedCount = this.menu.stream()
                .filter(d -> d.getStatus() == DishStatus.PUBLISHED)
                .count();

        if (currentlyPublishedCount >= MAX_PUBLISHED_DISHES) {
            throw new TooManyPublishedDishesException("Cannot mark back in stock. A restaurant can have at most " + MAX_PUBLISHED_DISHES + " published dishes.");
        }

        dish.setStatus(DishStatus.PUBLISHED);

        this.domainEvents.add(new DishBackInStockEvent(
                this.restaurantId.uuid(), dish.getDishId().uuid(), dish.getDishName()
        ));
    }

    public void restockDish(DishId dishId) {
        this.markBackInStock(dishId);
    }

    public void openRestaurant() {
        if (this.open) return;
        this.open = true;
        this.domainEvents.add(new RestaurantReopenedEvent(this.restaurantId.uuid()));
    }

    public void closeRestaurant() {
        if (!this.open) return;
        this.open = false;
        this.domainEvents.add(new RestaurantClosedEvent(this.restaurantId.uuid()));
    }

    public boolean isOpen() { return open; }

    public Map<DayOfWeek, TimeRange> getOpeningHours() { return openingHours; }
    public Duration getDefaultPreparationTime() { return defaultPreparationTime; }
    public RestaurantId getRestaurantId() { return restaurantId; }
    public String getAddress() { return address; }
    public Cuisine getCuisine() { return cuisine; }
    public List<DomainEvent> getDomainEvents() { return domainEvents; }
    public String getName() { return name; }
    public String getUrl() { return url; }
    public List<Dish> getMenu() { return menu; }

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
                ", menuSize=" + (menu != null ? menu.size() : 0) +
                ", open=" + isOpen() +
                '}';
    }
}

