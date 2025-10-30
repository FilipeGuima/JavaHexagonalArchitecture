package kdg.be.prog6.restaurant.core;

import kdg.be.prog6.restaurant.adapter.in.response.RestaurantDto;
import kdg.be.prog6.restaurant.domain.RestaurantId;
import kdg.be.prog6.restaurant.port.in.FindRestaurantsByTimeQuery;
import kdg.be.prog6.restaurant.port.out.LoadRestaurantPort;
import kdg.be.prog6.restaurant.port.out.LoadOpeningHoursPort;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Service
public class FindRestaurantsByTimeQueryImpl implements FindRestaurantsByTimeQuery {

    private final LoadOpeningHoursPort openingHoursRepository;
    private final LoadRestaurantPort loadRestaurantPort;

    public FindRestaurantsByTimeQueryImpl(
            LoadOpeningHoursPort openingHoursRepository,
            LoadRestaurantPort loadRestaurantPort) {
        this.openingHoursRepository = openingHoursRepository;
        this.loadRestaurantPort = loadRestaurantPort;
    }

    @Override
    public List<RestaurantDto> findOpenRestaurants(DayOfWeek day, LocalTime time) {
        List<UUID> restaurantIds = openingHoursRepository.findRestaurantIdsOpenAt(day, time);

        return restaurantIds.stream()
                .map(id -> loadRestaurantPort.loadById(new RestaurantId(id)))
                .flatMap(java.util.Optional::stream)
                .map(RestaurantDtoMapper::toDto)
                .toList();
    }
}