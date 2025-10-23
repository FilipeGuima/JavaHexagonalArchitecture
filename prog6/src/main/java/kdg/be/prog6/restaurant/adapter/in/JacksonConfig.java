package kdg.be.prog6.restaurant.adapter.in;

import com.fasterxml.jackson.databind.module.SimpleModule;
import kdg.be.prog6.restaurant.domain.TimeRange;
import kdg.be.prog6.restaurant.adapter.in.json.TimeRangeDeserializer;
import kdg.be.prog6.restaurant.adapter.in.json.TimeRangeSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JacksonConfig {

    @Bean
    public SimpleModule timeRangeDeserializerModule() {
        SimpleModule module = new SimpleModule();
        module.addDeserializer(TimeRange.class, new TimeRangeDeserializer());
        module.addSerializer(TimeRange.class, new TimeRangeSerializer());
        return module;
    }
}