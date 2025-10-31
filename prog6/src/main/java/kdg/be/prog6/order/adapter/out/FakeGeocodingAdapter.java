package kdg.be.prog6.order.adapter.out;

import kdg.be.prog6.common.Coordinates;
import kdg.be.prog6.common.geo.GeocodingPort;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class FakeGeocodingAdapter implements GeocodingPort {
    @Override
    public Optional<Coordinates> geocode(String fullAddress) {
        Coordinates coords = CityCoordinates.findCoordinatesFromAddress(fullAddress);
        return Optional.of(coords);
    }
}