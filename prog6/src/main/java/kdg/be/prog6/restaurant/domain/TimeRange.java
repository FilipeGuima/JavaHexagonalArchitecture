package kdg.be.prog6.restaurant.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.persistence.Embeddable;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Embeddable
public record TimeRange(LocalTime open, LocalTime close) {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    @JsonCreator
    public static TimeRange fromString(String timeRange) {
        String[] parts = timeRange.split("-");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid time range format: " + timeRange);
        }
        return new TimeRange(LocalTime.parse(parts[0], FORMATTER), LocalTime.parse(parts[1], FORMATTER));
    }
}