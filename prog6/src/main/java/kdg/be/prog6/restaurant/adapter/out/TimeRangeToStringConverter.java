package kdg.be.prog6.restaurant.adapter.out;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import kdg.be.prog6.restaurant.domain.TimeRange;
import kdg.be.prog6.restaurant.domain.exceptions.InvalidTimeRangeFormatException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Converter(autoApply = true)
public class TimeRangeToStringConverter implements AttributeConverter<TimeRange, String> {

    private final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    @Override
    public String convertToDatabaseColumn(TimeRange timeRange) {
        if (timeRange == null) {
            return null;
        }
        return timeRange.open().format(FORMATTER) + "-" + timeRange.close().format(FORMATTER);
    }

    @Override
    public TimeRange convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isEmpty()) {
            return null;
        }
        String[] parts = dbData.split("-");
        if (parts.length != 2) {
            throw new InvalidTimeRangeFormatException("Invalid time range format in database: " + dbData);
        }
        return new TimeRange(LocalTime.parse(parts[0], FORMATTER), LocalTime.parse(parts[1], FORMATTER));
    }
}