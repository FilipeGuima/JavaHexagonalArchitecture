package kdg.be.prog6.restaurant.domain.exceptions;

public class OwnerNotFoundException extends Exception {
    public OwnerNotFoundException(String message) {
        super(message);
    }
}