package kdg.be.prog6.restaurant.core;

import kdg.be.prog6.restaurant.adapter.out.OpeningHoursJdbcRepository;
import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.port.in.FindRestaurantsByTimeQuery;
import kdg.be.prog6.restaurant.port.out.LoadRestaurantPort;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class FindRestaurantsByTimeQueryImpl implements FindRestaurantsByTimeQuery {

    private final OpeningHoursJdbcRepository openingHoursRepository;
    private final LoadRestaurantPort loadRestaurantPort;

    public FindRestaurantsByTimeQueryImpl(
            OpeningHoursJdbcRepository openingHoursRepository,
            LoadRestaurantPort loadRestaurantPort) {
        this.openingHoursRepository = openingHoursRepository;
        this.loadRestaurantPort = loadRestaurantPort;
    }

    @Override
    public List<Restaurant> findOpenRestaurants(DayOfWeek day, LocalTime time) {
        List<UUID> restaurantIds = openingHoursRepository.findRestaurantIdsOpenAt(day, time);

        return restaurantIds.stream()
                .map(id -> loadRestaurantPort.loadById(new kdg.be.prog6.restaurant.domain.RestaurantId(id)))
                .flatMap(opt -> opt.stream())
                .collect(Collectors.toList());
    }
}