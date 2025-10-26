package kdg.be.prog6.restaurant.domain.exceptions;

public class InvalidScheduleDishChangesRequestException extends IllegalArgumentException {
    public InvalidScheduleDishChangesRequestException(String message) {
        super(message);
    }
}

