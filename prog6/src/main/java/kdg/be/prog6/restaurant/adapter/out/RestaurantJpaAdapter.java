package kdg.be.prog6.restaurant.adapter.out;

import kdg.be.prog6.restaurant.domain.Dish;
import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.domain.RestaurantId;
import kdg.be.prog6.restaurant.domain.TimeRange;
import kdg.be.prog6.restaurant.domain.OwnerId;
import kdg.be.prog6.restaurant.port.out.LoadRestaurantPort;
import kdg.be.prog6.restaurant.port.out.UpdateRestaurantPort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
public class RestaurantJpaAdapter implements LoadRestaurantPort, UpdateRestaurantPort {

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
        return restaurantRepository.findById(restaurantId.uuid())
                .map(this::mapToRestaurantDomainEntity);
    }

    @Override
    public Restaurant update(Restaurant restaurant) {
        RestaurantJpaEntity entity = mapToRestaurantJpaEntity(restaurant);
        restaurantRepository.save(entity);
        return restaurant;
    }

    private Restaurant mapToRestaurantDomainEntity(RestaurantJpaEntity entity) {
        return new Restaurant(
                RestaurantId.of(entity.getId()),
                OwnerId.DEFAULT_OWNER.uuid(), // hardcoded
                entity.getName(),
                entity.getAddress(),
                entity.getUrl(),
                entity.getCuisine(),
                entity.getOpeningHours() == null ? Map.of() : entity.getOpeningHours().stream()
                        .collect(Collectors.toMap(
                                OpeningHourJpaEntity::getDay,
                                h -> new TimeRange(h.getOpen(), h.getClose())
                        )),
                entity.getDefaultPreparationTime(),
                entity.getMenu() == null ? List.of() : entity.getMenu().stream()
                        .map(this::mapToDishDomainEntity)
                        .collect(Collectors.toList()),
                entity.isOpen()
        );
    }

    private Dish mapToDishDomainEntity(DishJpaEntity embeddable) {
        return new Dish(
                embeddable.getDishId(),
                embeddable.getDishName(),
                embeddable.getType(),
                embeddable.getFoodTags(),
                embeddable.getDescription(),
                embeddable.getPrice(),
                embeddable.getPicture(),
                embeddable.getStatus()
        );
    }
    private DishJpaEntity mapToDishJpaEntity(Dish dish) {

        DishJpaEntity embeddable = new DishJpaEntity();
        embeddable.setDishId(dish.getDishId());
        embeddable.setDishName(dish.getDishName());
        embeddable.setType(dish.getType());
        embeddable.setFoodTags(dish.getFoodTags());
        embeddable.setDescription(dish.getDescription());
        embeddable.setPrice(dish.getPrice());
        embeddable.setPicture(dish.getPicture());
        embeddable.setStatus(dish.getStatus());
        return embeddable;
    }

    private RestaurantJpaEntity mapToRestaurantJpaEntity(Restaurant restaurant) {
        RestaurantJpaEntity entity = new RestaurantJpaEntity();
        entity.setId(restaurant.getRestaurantId().uuid());
        entity.setName(restaurant.getName());
        entity.setAddress(restaurant.getAddress());
        entity.setUrl(restaurant.getUrl());
        entity.setCuisine(restaurant.getCuisine());
        entity.setOpeningHours(restaurant.getOpeningHours() == null ? Set.of() : restaurant.getOpeningHours().entrySet().stream()
                .map(e -> new OpeningHourJpaEntity(e.getKey(), e.getValue().open(), e.getValue().close()))
                .collect(Collectors.toSet())
        );
        entity.setDefaultPreparationTime(restaurant.getDefaultPreparationTime());
        entity.setMenu(
                restaurant.getMenu() == null ? Set.of() : restaurant.getMenu().stream()
                        .map(this::mapToDishJpaEntity)
                        .collect(Collectors.toSet())
        );
        entity.setOpen(restaurant.isOpen());
        return entity;
    }
}