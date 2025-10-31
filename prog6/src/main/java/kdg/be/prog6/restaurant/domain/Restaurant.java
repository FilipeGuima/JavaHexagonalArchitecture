package kdg.be.prog6.restaurant.domain;

import kdg.be.prog6.common.Address;
import kdg.be.prog6.common.Coordinates;
import kdg.be.prog6.common.events.*;
import kdg.be.prog6.common.events.payload.AddressPayload;
import kdg.be.prog6.common.events.payload.CoordinatesPayload;
import kdg.be.prog6.common.events.payload.TimeRangePayload;
import kdg.be.prog6.restaurant.domain.exceptions.DishNameNotUniqueException;
import kdg.be.prog6.restaurant.domain.exceptions.TooManyPublishedDishesException;
import kdg.be.prog6.restaurant.domain.exceptions.DishNotFoundException;
import kdg.be.prog6.restaurant.domain.exceptions.InvalidDishStatusTransitionException;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class Restaurant {

    private static final int MAX_PUBLISHED_DISHES = 10;

    private RestaurantId restaurantId;
    private UUID ownerId;
    private String name;
    private Address address;
    private Coordinates coordinates;
    private String url;
    private String contactEmail;
    private Cuisine cuisine;
    private Map<DayOfWeek, TimeRange> openingHours;
    private Duration defaultPreparationTime;

    private final List<DomainEvent> domainEvents = new ArrayList<>();

    private List<Dish> menu = new ArrayList<>();

    private boolean open;

    public static Restaurant create(UUID ownerId, Address address, Coordinates coordinates, Cuisine cuisine, String name, String url, String contactEmail, Map<DayOfWeek, TimeRange> openingHours, Duration defaultPreparationTime) {
        return new Restaurant(ownerId, address, coordinates, cuisine, name, url, contactEmail, openingHours, defaultPreparationTime);
    }

    public static Restaurant rehydrate(RestaurantId restaurantId, UUID ownerId, String name, Address address, Coordinates coordinates, String url, String contactEmail, Cuisine cuisine, Map<DayOfWeek, TimeRange> openingHours, Duration defaultPreparationTime, List<Dish> menu, boolean open) {
        return new Restaurant(restaurantId, ownerId, name, address, coordinates, url, contactEmail, cuisine, openingHours, defaultPreparationTime, menu, open);
    }

    private Restaurant(UUID ownerId, Address address, Coordinates coordinates, Cuisine cuisine, String name, String url, String contactEmail, Map<DayOfWeek, TimeRange> openingHours, Duration defaultPreparationTime) {
        this.restaurantId = RestaurantId.create();
        this.ownerId = ownerId;
        this.name = name;
        this.address = address;
        this.coordinates = coordinates;
        this.url = url;
        this.contactEmail = contactEmail;
        this.cuisine = cuisine;
        this.openingHours = openingHours;
        this.defaultPreparationTime = defaultPreparationTime;
        this.menu = new ArrayList<>();
        this.open = true;

        Map<DayOfWeek, TimeRangePayload> eventOpeningHours = this.openingHours == null ? Map.of() :
                this.openingHours.entrySet().stream()
                        .collect(Collectors.toMap(
                                Map.Entry::getKey,
                                e -> new TimeRangePayload(e.getValue().open(), e.getValue().close())
                        ));

        this.domainEvents.add(new RestaurantOpenedEvent(
                LocalDateTime.now(),
                this.ownerId,
                this.restaurantId.uuid(),
                this.name,
                AddressPayload.fromDomain(this.address),
                CoordinatesPayload.fromDomain(this.coordinates),
                eventOpeningHours,
                this.defaultPreparationTime
        ));
    }

    public Restaurant(RestaurantId restaurantId, UUID ownerId, String name, Address address, Coordinates coordinates, String url, String contactEmail, Cuisine cuisine, Map<DayOfWeek, TimeRange> openingHours, Duration defaultPreparationTime, List<Dish> menu, boolean open) {
        this.restaurantId = restaurantId;
        this.ownerId = ownerId;
        this.name = name;
        this.address = address;
        this.coordinates = coordinates;
        this.url = url;
        this.contactEmail = contactEmail;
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
                this.restaurantId.uuid(), newDish.getDishId().uuid(), newDish.getDishName(), newDish.getPrice()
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
                this.restaurantId.uuid(), updatedDish.getDishId().uuid(), updatedDish.getDishName(), updatedDish.getPrice()
        ));
    }

    public void publishDish(DishId dishIdToPublish) {
        BigDecimal beforeAvg = averagePublishedDishPrice();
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
                this.restaurantId.uuid(), dish.getDishId().uuid(), dish.getDishName(),dish.getPrice()
        ));

        BigDecimal afterAvg = averagePublishedDishPrice();
        emitAveragePriceChangedIfDifferent(beforeAvg, afterAvg);
    }

    public void unpublishDish(DishId dishIdToUnpublish) {
        BigDecimal beforeAvg = averagePublishedDishPrice();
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

        BigDecimal afterAvg = averagePublishedDishPrice();
        emitAveragePriceChangedIfDifferent(beforeAvg, afterAvg);
    }

    public void markOutOfStock(DishId dishId) {
        BigDecimal beforeAvg = averagePublishedDishPrice();
        Dish dish = this.menu.stream()
                .filter(d -> d.getDishId().equals(dishId))
                .findFirst()
                .orElseThrow(() -> new DishNotFoundException("Dish with ID " + dishId.uuid() + " not found in menu."));

        if (dish.getStatus() == DishStatus.OUT_OF_STOCK) {
            return;
        }

        dish.setStatus(DishStatus.OUT_OF_STOCK);

        this.domainEvents.add(new DishMarkedOutOfStockEvent(
                this.restaurantId.uuid(), dish.getDishId().uuid(), dish.getDishName()
        ));

        BigDecimal afterAvg = averagePublishedDishPrice();
        emitAveragePriceChangedIfDifferent(beforeAvg, afterAvg);
    }

    public void markBackInStock(DishId dishId) {
        BigDecimal beforeAvg = averagePublishedDishPrice();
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

        this.domainEvents.add(new DishPublishedEvent(
                this.restaurantId.uuid(), dish.getDishId().uuid(), dish.getDishName(),dish.getPrice()
        ));

        BigDecimal afterAvg = averagePublishedDishPrice();
        emitAveragePriceChangedIfDifferent(beforeAvg, afterAvg);
    }

    private void emitAveragePriceChangedIfDifferent(BigDecimal before, BigDecimal after) {
        if (before == null) before = BigDecimal.ZERO;
        if (after == null) after = BigDecimal.ZERO;
        if (before.compareTo(after) != 0) {
            this.domainEvents.add(new RestaurantAveragePriceUpdatedEvent(
                    this.restaurantId.uuid(), Instant.now(), after
            ));
        }
    }

    private BigDecimal averagePublishedDishPrice() {
        List<Dish> published = this.menu == null ? List.of() : this.menu.stream()
                .filter(d -> d.getStatus() == DishStatus.PUBLISHED)
                .collect(Collectors.toList());
        if (published.isEmpty()) return BigDecimal.ZERO;
        BigDecimal sum = published.stream()
                .map(Dish::getPrice)
                .filter(p -> p != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(published.size()), 2, java.math.RoundingMode.HALF_UP);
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
    public UUID getOwnerId() { return ownerId; }
    public Address getAddress() { return address; }
    public Coordinates getCoordinates() { return coordinates; }
    public Cuisine getCuisine() { return cuisine; }
    public List<DomainEvent> getDomainEvents() { return domainEvents; }
    public String getName() { return name; }
    public String getUrl() { return url; }
    public List<Dish> getMenu() { return menu; }
    public String getContactEmail() { return contactEmail; }

    @Override
    public String toString() {
        return "Restaurant{" +
                "address='" + (address != null ? address.street() + " " + address.houseNumber() + ", " + address.postalCode() + " " + address.city() + (address.country() != null ? ", " + address.country() : "") : null) + '\'' +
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
