package kdg.be.prog6.order.domain.exceptions;

public class InvalidOrderStatusTransitionException extends IllegalStateException {
    public InvalidOrderStatusTransitionException(String message) {
        super(message);
    }
}

