package kdg.be.prog6.restaurant.port.out;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public interface LoadOpeningHoursPort {
    List<UUID> findRestaurantIdsOpenAt(DayOfWeek day, LocalTime time);
}

