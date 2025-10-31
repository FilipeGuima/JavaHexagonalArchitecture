package kdg.be.prog6.order.adapter.out;

import kdg.be.prog6.common.Coordinates;

import java.util.LinkedHashMap;
import java.util.Map;

public class CityCoordinates {

    private static final Map<String, Coordinates> CITIES = new LinkedHashMap<>() {{
        put("antwerp", new Coordinates(51.2194, 4.4025));
        put("rotterdam", new Coordinates(51.9244, 4.4777));
        put("paris", new Coordinates(48.8566, 2.3522));
        put("marseille", new Coordinates(43.2965, 5.3698));
        put("dublin", new Coordinates(53.3498, -6.2603));
        put("madrid", new Coordinates(40.4168, -3.7038));
    }};

    public static final Coordinates DEFAULT_LOCATION = new Coordinates(51.2194, 4.4025);

    public static Coordinates findCoordinatesFromAddress(String fullAddress) {
        if (fullAddress == null || fullAddress.isBlank()) {
            return DEFAULT_LOCATION;
        }
        String lowerAddress = fullAddress.toLowerCase();
        for (Map.Entry<String, Coordinates> entry : CITIES.entrySet()) {
            if (lowerAddress.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        return DEFAULT_LOCATION;
    }
}
