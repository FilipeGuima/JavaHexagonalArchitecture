package kdg.be.prog6.restaurant.core;

import kdg.be.prog6.restaurant.adapter.in.response.DishDto;
import kdg.be.prog6.restaurant.adapter.in.response.RestaurantDto;
import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.domain.DishStatus;

import java.util.stream.Collectors;

public final class RestaurantDtoMapper {
    private RestaurantDtoMapper() {}

    static RestaurantDto toDto(Restaurant restaurant) {
        return new RestaurantDto(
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
                        .filter(d -> d.getStatus() == DishStatus.PUBLISHED || d.getStatus() == DishStatus.OUT_OF_STOCK)
                        .map(d -> new DishDto(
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
