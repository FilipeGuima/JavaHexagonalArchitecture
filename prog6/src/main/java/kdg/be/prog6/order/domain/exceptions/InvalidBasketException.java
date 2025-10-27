package kdg.be.prog6.order.domain.exceptions;

public class InvalidBasketException extends RuntimeException {
    public InvalidBasketException(String message) {
        super(message);
    }
}

