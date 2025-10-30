package kdg.be.prog6.restaurant.port.out;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface LoadPriceHistoryPort {

    record Entry(LocalDate date, BigDecimal price) {}

    List<Entry> loadHistory(UUID restaurantId);
}