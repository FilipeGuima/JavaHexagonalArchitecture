package kdg.be.prog6.restaurant.adapter.in;

import com.fasterxml.jackson.databind.Module;
import com.fasterxml.jackson.databind.module.SimpleModule;
import kdg.be.prog6.restaurant.adapter.in.json.TimeRangeDeserializer;
import kdg.be.prog6.restaurant.adapter.in.json.TimeRangeSerializer;
import kdg.be.prog6.restaurant.domain.TimeRange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JacksonConfig {

    @Bean
    public Module timeRangeModule() {
        SimpleModule module = new SimpleModule();
        module.addSerializer(TimeRange.class, new TimeRangeSerializer());
        module.addDeserializer(TimeRange.class, new TimeRangeDeserializer());
        return module;
    }
}