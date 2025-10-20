package kdg.be.prog6.restaurant.domain.exceptions;

public class DishNameNotUniqueException extends IllegalStateException {
    public DishNameNotUniqueException(String message) {
        super(message);
    }
}
