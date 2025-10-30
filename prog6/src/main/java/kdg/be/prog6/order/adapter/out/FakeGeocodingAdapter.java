package kdg.be.prog6.order.adapter.out;

import kdg.be.prog6.common.Coordinates;
import kdg.be.prog6.common.geo.GeocodingPort;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Random;

@Component
public class FakeGeocodingAdapter implements GeocodingPort {
    private final Random random = new Random();
    @Override
    public Optional<Coordinates> geocode(String fullAddress) {
        double lat = -90.0 + (180.0 * random.nextDouble());
        double lng = -180.0 + (360.0 * random.nextDouble());

        Coordinates randomCoords = new Coordinates(lat, lng);

        return Optional.of(randomCoords);
    }
}