package kdg.be.prog6.restaurant.domain.exceptions;

public class InvalidTimeRangeFormatException extends IllegalArgumentException {
    public InvalidTimeRangeFormatException(String message) {
        super(message);
    }
}

