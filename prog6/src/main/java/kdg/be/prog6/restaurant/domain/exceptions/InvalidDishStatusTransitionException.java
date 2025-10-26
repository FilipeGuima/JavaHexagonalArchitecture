package kdg.be.prog6.restaurant.domain.exceptions;

public class InvalidDishStatusTransitionException extends IllegalStateException {
    public InvalidDishStatusTransitionException(String message) {
        super(message);
    }
}

