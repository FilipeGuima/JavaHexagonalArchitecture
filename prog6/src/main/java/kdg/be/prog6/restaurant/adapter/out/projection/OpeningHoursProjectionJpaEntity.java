package kdg.be.prog6.restaurant.adapter.out.projection;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.UUID;

public class OpeningHoursProjectionJpaEntity {

    private UUID restaurantId;

    private DayOfWeek dayOfWeek;

    private LocalTime openTime;

    private LocalTime closeTime;

    public OpeningHoursProjectionJpaEntity() {}

    public OpeningHoursProjectionJpaEntity(UUID restaurantId, DayOfWeek dayOfWeek, LocalTime openTime, LocalTime closeTime) {
        this.restaurantId = restaurantId;
        this.dayOfWeek = dayOfWeek;
        this.openTime = openTime;
        this.closeTime = closeTime;
    }

    public LocalTime getCloseTime() {
        return closeTime;
    }

    public void setCloseTime(LocalTime closeTime) {
        this.closeTime = closeTime;
    }

    public DayOfWeek getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(DayOfWeek dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public LocalTime getOpenTime() {
        return openTime;
    }

    public void setOpenTime(LocalTime openTime) {
        this.openTime = openTime;
    }

    public UUID getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(UUID restaurantId) {
        this.restaurantId = restaurantId;
    }
}