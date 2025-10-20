package kdg.be.prog6.restaurant.adapter.out.projection;

import java.io.Serializable;
import java.time.DayOfWeek;
import java.util.Objects;
import java.util.UUID;

public class OpeningHoursProjectionId implements Serializable {
    private UUID restaurantId;
    private DayOfWeek dayOfWeek;

    public OpeningHoursProjectionId() {}

    public OpeningHoursProjectionId(UUID restaurantId, DayOfWeek dayOfWeek) {
        this.restaurantId = restaurantId;
        this.dayOfWeek = dayOfWeek;
    }

    public DayOfWeek getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(DayOfWeek dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public UUID getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(UUID restaurantId) {
        this.restaurantId = restaurantId;
    }
}