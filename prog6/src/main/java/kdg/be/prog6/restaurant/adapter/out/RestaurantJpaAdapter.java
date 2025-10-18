package kdg.be.prog6.restaurant.adapter.out;

import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.port.out.LoadRestaurantPort;
import kdg.be.prog6.restaurant.port.out.UpdateRestaurantPort;
import org.springframework.stereotype.Repository;

import java.util.List;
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
    public Restaurant update(Restaurant restaurant) {
        RestaurantJpaEntity entity = mapToRestaurantJpaEntity(restaurant);
        restaurantRepository.save(entity);
        return restaurant;
    }

    private Restaurant mapToRestaurantDomainEntity(RestaurantJpaEntity entity) {
        return new Restaurant(
                entity.getId(),
                entity.getAddress(),
                entity.getCuisine(),
                entity.getName(),
                entity.getUrl(),
                entity.getOpeningHours(),
                entity.getDefaultPreparationTime()
        );
    }

    private RestaurantJpaEntity mapToRestaurantJpaEntity(Restaurant restaurant) {
        RestaurantJpaEntity entity = new RestaurantJpaEntity();
        entity.setId(restaurant.getRestaurantId().uuid());
        entity.setName(restaurant.getName());
        entity.setAddress(restaurant.getAddress());
        entity.setUrl(restaurant.getUrl());
        entity.setCuisine(restaurant.getCuisine());
        entity.setOpeningHours(restaurant.getOpeningHours());
        entity.setDefaultPreparationTime(restaurant.getDefaultPreparationTime());
        return entity;
    }
}