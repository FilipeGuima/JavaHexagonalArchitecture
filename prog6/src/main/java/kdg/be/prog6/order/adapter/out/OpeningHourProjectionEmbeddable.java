package kdg.be.prog6.order.adapter.out;

import jakarta.persistence.*;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Objects;

@Embeddable
public class OpeningHourProjectionEmbeddable {

    @Enumerated(EnumType.STRING)
    @Column(name = "day")
    private DayOfWeek day;

    @Column(name = "open_time")
    private LocalTime open;

    @Column(name = "close_time")
    private LocalTime close;

    public OpeningHourProjectionEmbeddable() {}

    public OpeningHourProjectionEmbeddable(DayOfWeek day, LocalTime open, LocalTime close) {
        this.day = day;
        this.open = open;
        this.close = close;
    }

    public DayOfWeek getDay() { return day; }
    public LocalTime getOpen() { return open; }
    public LocalTime getClose() { return close; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OpeningHourProjectionEmbeddable that = (OpeningHourProjectionEmbeddable) o;
        return day == that.day && Objects.equals(open, that.open) && Objects.equals(close, that.close);
    }

    @Override
    public int hashCode() { return Objects.hash(day, open, close); }
}

