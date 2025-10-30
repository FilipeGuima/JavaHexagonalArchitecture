package kdg.be.prog6.restaurant.core;

import kdg.be.prog6.restaurant.adapter.in.response.DishDto;
import kdg.be.prog6.restaurant.domain.Dish;
import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.domain.RestaurantId;
import kdg.be.prog6.restaurant.domain.Type;
import kdg.be.prog6.restaurant.domain.FoodTag;
import kdg.be.prog6.restaurant.domain.DishStatus;
import kdg.be.prog6.restaurant.port.in.FindMenuQuery;
import kdg.be.prog6.restaurant.port.out.LoadRestaurantPort;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class FindMenuQueryImpl implements FindMenuQuery {

    private final LoadRestaurantPort loadRestaurantPort;

    public FindMenuQueryImpl(LoadRestaurantPort loadRestaurantPort) {
        this.loadRestaurantPort = loadRestaurantPort;
    }

    @Override
    public List<DishDto> find(UUID restaurantId, Criteria criteria) {
        Optional<Restaurant> restaurantOpt = loadRestaurantPort.loadById(RestaurantId.of(restaurantId));

        if (restaurantOpt.isEmpty()) {
            return List.of();
        }

        Restaurant restaurant = restaurantOpt.get();
        Stream<Dish> menuStream = restaurant.getMenu().stream()
                .filter(dish -> dish.getStatus() == DishStatus.PUBLISHED || dish.getStatus() == DishStatus.OUT_OF_STOCK);

        if (criteria.type().isPresent()) {
            Type type = criteria.type().get();
            menuStream = menuStream.filter(dish -> dish.getType() == type);
        }

        if (criteria.foodTags().isPresent() && !criteria.foodTags().get().isEmpty()) {
            java.util.Set<FoodTag> tagsSet = new java.util.HashSet<>(criteria.foodTags().get());
            menuStream = menuStream.filter(dish -> {
                var dishTags = dish.getFoodTags();
                if (dishTags == null || dishTags.isEmpty()) return false;
                return dishTags.containsAll(tagsSet);
            });
        }

        Comparator<Dish> comparator = getComparator(criteria.sortBy().orElse(SortBy.NAME_ASC));

        return menuStream
                .sorted(comparator)
                .map(d -> new DishDto(
                        d.getDishId().uuid(),
                        d.getDishName(),
                        d.getType(),
                        d.getFoodTags(),
                        d.getDescription(),
                        d.getPrice(),
                        d.getPicture(),
                        d.getStatus()
                ))
                .collect(Collectors.toList());
    }

    private Comparator<Dish> getComparator(SortBy sortBy) {
        return switch (sortBy) {
            case PRICE_ASC -> Comparator.comparing(Dish::getPrice);
            case PRICE_DESC -> Comparator.comparing(Dish::getPrice).reversed();
            case NAME_DESC -> Comparator.comparing(Dish::getDishName, String.CASE_INSENSITIVE_ORDER).reversed();
            default -> Comparator.comparing(Dish::getDishName, String.CASE_INSENSITIVE_ORDER);
        };
    }
}
