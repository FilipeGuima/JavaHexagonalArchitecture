package kdg.be.prog6.restaurant.port.in;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface GetPriceEvolutionQuery {

    List<PriceEvolutionDto> getHistory(UUID restaurantId);

    record PriceEvolutionDto(LocalDate date, String category) {}
}