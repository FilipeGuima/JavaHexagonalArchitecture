package kdg.be.prog6.restaurant.core;

import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.domain.RestaurantId;
import kdg.be.prog6.restaurant.port.in.FindRestaurantsByTimeQuery;
import kdg.be.prog6.restaurant.port.out.LoadRestaurantPort;
import kdg.be.prog6.restaurant.port.out.OpeningHoursPort;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class FindRestaurantsByTimeQueryImpl implements FindRestaurantsByTimeQuery {

    private final OpeningHoursPort openingHoursRepository;
    private final LoadRestaurantPort loadRestaurantPort;

    public FindRestaurantsByTimeQueryImpl(
            OpeningHoursPort openingHoursRepository,
            LoadRestaurantPort loadRestaurantPort) {
        this.openingHoursRepository = openingHoursRepository;
        this.loadRestaurantPort = loadRestaurantPort;
    }

    @Override
    public List<Restaurant> findOpenRestaurants(DayOfWeek day, LocalTime time) {
        List<UUID> restaurantIds = openingHoursRepository.findRestaurantIdsOpenAt(day, time);

        return restaurantIds.stream()
                .map(id -> loadRestaurantPort.loadById(new RestaurantId(id)))
                .flatMap(java.util.Optional::stream)
                .collect(Collectors.toList());
    }
}