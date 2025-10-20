package kdg.be.prog6.restaurant.domain.exceptions;

public class TooManyPublishedDishesException extends RuntimeException {
    public TooManyPublishedDishesException(String message) {
        super(message);
    }
}
