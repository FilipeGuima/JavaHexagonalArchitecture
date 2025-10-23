package kdg.be.prog6.restaurant.adapter.in.json;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import kdg.be.prog6.restaurant.domain.TimeRange;

import java.io.IOException;
import java.time.format.DateTimeFormatter;

public class TimeRangeSerializer extends JsonSerializer<TimeRange> {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    @Override
    public void serialize(TimeRange value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (value == null) {
            gen.writeNull();
            return;
        }
        String str = value.open().format(FORMATTER) + "-" + value.close().format(FORMATTER);
        gen.writeString(str);
    }
}

