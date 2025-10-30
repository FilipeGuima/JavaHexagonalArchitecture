package kdg.be.prog6.restaurant.port.in;

import kdg.be.prog6.restaurant.adapter.in.response.DishDto;
import kdg.be.prog6.restaurant.domain.FoodTag;
import kdg.be.prog6.restaurant.domain.Type;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FindMenuQuery {

    enum SortBy {
        PRICE_ASC,
        PRICE_DESC,
        NAME_ASC,
        NAME_DESC
    }

    record Criteria(
            Optional<Type> type,
            Optional<List<FoodTag>> foodTags,
            Optional<SortBy> sortBy
    ) {}

    /**
     * Finds a menu for a specific restaurant, applying filters and sorting.
     * @return A list of DishDto, or an empty list if the restaurant is not found.
     */
    List<DishDto> find(UUID restaurantId, Criteria criteria);
}

