package kdg.be.prog6.common.geo;

import kdg.be.prog6.common.Coordinates;

import java.util.Optional;

public interface GeocodingPort {
    Optional<Coordinates> geocode(String fullAddress);
}
