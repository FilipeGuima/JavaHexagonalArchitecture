package kdg.be.prog6.common.events.payload;

import kdg.be.prog6.common.Coordinates;

public record CoordinatesPayload(double lat, double lng) {
    public static CoordinatesPayload fromDomain(Coordinates c) {
        if (c == null) return null;
        return new CoordinatesPayload(c.latitude(), c.longitude());
    }
}