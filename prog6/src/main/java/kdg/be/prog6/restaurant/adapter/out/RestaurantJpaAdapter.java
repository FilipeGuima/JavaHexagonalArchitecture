package kdg.be.prog6.restaurant.adapter.out;

import kdg.be.prog6.common.Address;
import kdg.be.prog6.common.Coordinates;
import kdg.be.prog6.restaurant.domain.Dish;
import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.domain.RestaurantId;
import kdg.be.prog6.restaurant.port.out.LoadRestaurantPort;
import kdg.be.prog6.restaurant.port.out.SaveRestaurantPort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.UUID;

@Repository
public class RestaurantJpaAdapter implements LoadRestaurantPort, SaveRestaurantPort {

    private final RestaurantJpaRepository restaurantRepository;

    public RestaurantJpaAdapter(RestaurantJpaRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;
    }

    @Override
    public List<Restaurant> loadAllRestaurants() {
        return restaurantRepository.findAll().stream()
                .map(this::mapToRestaurantDomainEntity)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Restaurant> loadById(RestaurantId restaurantId) {
        UUID id = restaurantId.uuid();
        return restaurantRepository.findById(id)
                .map(this::mapToRestaurantDomainEntity);
    }

    @Override
    public Optional<Restaurant> loadByOwnerId(UUID ownerId) {
        return restaurantRepository.findByOwnerId(ownerId)
                .map(this::mapToRestaurantDomainEntity);
    }

    @Override
    public Restaurant update(Restaurant restaurant) {
        RestaurantJpaEntity entity = mapToRestaurantJpaEntity(restaurant);
        restaurantRepository.save(entity);
        return restaurant;
    }

    private Restaurant mapToRestaurantDomainEntity(RestaurantJpaEntity entity) {
        Address address = new Address(entity.getStreet(), entity.getHouseNumber(), entity.getPostalCode(), entity.getCity(), entity.getCountry());
        Coordinates coordinates = null;
        if (entity.getLatitude() != null && entity.getLongitude() != null) {
            try {
                coordinates = new Coordinates(entity.getLatitude(), entity.getLongitude());
            } catch (Exception ignored) {
            }
        }
        return Restaurant.rehydrate(
                RestaurantId.of(entity.getId()),
                entity.getOwnerId(),
                entity.getName(),
                address,
                coordinates,
                entity.getUrl(),
                entity.getContactEmail(),
                entity.getCuisine(),
                entity.getOpeningHours() == null ? Map.of() : entity.getOpeningHours().stream()
                        .collect(Collectors.toMap(
                                OpeningHourJpaEntity::getDay,
                                OpeningHourJpaEntity::toTimeRange
                        )),
                entity.getDefaultPreparationTime(),
                entity.getMenu() == null ? List.of() : entity.getMenu().stream()
                        .map(this::mapToDishDomainEntity)
                        .collect(Collectors.toList()),
                entity.isOpen()
        );
    }

    private Dish mapToDishDomainEntity(DishJpaEntity entity) {
        return new Dish(
                entity.getDishId(),
                entity.getDishName(),
                entity.getType(),
                entity.getFoodTags(),
                entity.getDescription(),
                entity.getPrice(),
                entity.getPicture(),
                entity.getStatus()
        );
    }
    private DishJpaEntity mapToDishJpaEntity(Dish dish) {

        DishJpaEntity entity = new DishJpaEntity();
        entity.setDishId(dish.getDishId());
        entity.setDishName(dish.getDishName());
        entity.setType(dish.getType());
        entity.setFoodTags(dish.getFoodTags());
        entity.setDescription(dish.getDescription());
        entity.setPrice(dish.getPrice());
        entity.setPicture(dish.getPicture());
        entity.setStatus(dish.getStatus());
        return entity;
    }

    private RestaurantJpaEntity mapToRestaurantJpaEntity(Restaurant restaurant) {
        Set<OpeningHourJpaEntity> openingHours = restaurant.getOpeningHours() == null ? Set.of() : restaurant.getOpeningHours().entrySet().stream()
                .map(e -> new OpeningHourJpaEntity(e.getKey(), e.getValue().open(), e.getValue().close()))
                .collect(Collectors.toSet());
        Set<DishJpaEntity> menu = restaurant.getMenu() == null ? Set.of() : restaurant.getMenu().stream()
                .map(this::mapToDishJpaEntity)
                .collect(Collectors.toSet());

        return new RestaurantJpaEntity(
                restaurant.getRestaurantId().uuid(),
                restaurant.getOwnerId(),
                restaurant.getName(),
                restaurant.getAddress() != null ? restaurant.getAddress().street() : null,
                restaurant.getAddress() != null ? restaurant.getAddress().houseNumber() : null,
                restaurant.getAddress() != null ? restaurant.getAddress().postalCode() : null,
                restaurant.getAddress() != null ? restaurant.getAddress().city() : null,
                restaurant.getAddress() != null ? restaurant.getAddress().country() : null,
                restaurant.getCoordinates() != null ? restaurant.getCoordinates().latitude() : null,
                restaurant.getCoordinates() != null ? restaurant.getCoordinates().longitude() : null,
                restaurant.getUrl(),
                restaurant.getContactEmail(),
                restaurant.getCuisine(),
                openingHours,
                menu,
                restaurant.getDefaultPreparationTime(),
                restaurant.isOpen()
        );
    }
}