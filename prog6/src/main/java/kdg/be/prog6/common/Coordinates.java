package kdg.be.prog6.common;

import kdg.be.prog6.common.exceptions.InvalidCoordinatesException;

public record Coordinates(double latitude, double longitude) {
    public Coordinates {
        if (Double.isNaN(latitude) || latitude < -90.0 || latitude > 90.0) {
            throw new InvalidCoordinatesException("latitude must be between -90 and 90");
        }
        if (Double.isNaN(longitude) || longitude < -180.0 || longitude > 180.0) {
            throw new InvalidCoordinatesException("longitude must be between -180 and 180");
        }
    }
}
