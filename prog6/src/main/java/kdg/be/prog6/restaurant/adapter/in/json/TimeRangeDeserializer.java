package kdg.be.prog6.restaurant.adapter.in.json;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import kdg.be.prog6.restaurant.domain.TimeRange;

import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class TimeRangeDeserializer extends JsonDeserializer<TimeRange> {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    @Override
    public TimeRange deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String[] timeParts = p.getText().split("-");
        if (timeParts.length != 2) {
            throw new IOException("Invalid time range format");
        }
        LocalTime open = LocalTime.parse(timeParts[0], FORMATTER);
        LocalTime close = LocalTime.parse(timeParts[1], FORMATTER);
        return new TimeRange(open, close);
    }
}

