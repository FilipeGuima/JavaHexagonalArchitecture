package kdg.be.prog6.restaurant.core;

import kdg.be.prog6.restaurant.adapter.in.response.OwnerDishDto;
import kdg.be.prog6.restaurant.adapter.in.response.OwnerRestaurantDto;
import kdg.be.prog6.restaurant.domain.Restaurant;

import java.util.stream.Collectors;

public final class OwnerRestaurantDtoMapper {
    private OwnerRestaurantDtoMapper() {}

    static OwnerRestaurantDto toDto(Restaurant restaurant) {
        return new OwnerRestaurantDto(
                restaurant.getRestaurantId().uuid(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getCoordinates(),
                restaurant.getUrl(),
                restaurant.getDefaultPreparationTime(),
                restaurant.getCuisine(),
                restaurant.getOpeningHours(),
                restaurant.isOpen(),
                restaurant.getMenu().stream()
                        .map(d -> new OwnerDishDto(
                                d.getDishId().uuid(),
                                d.getDishName(),
                                d.getType(),
                                d.getFoodTags(),
                                d.getDescription(),
                                d.getPrice(),
                                d.getPicture(),
                                d.getStatus()
                        )).collect(Collectors.toList())
        );
    }
}