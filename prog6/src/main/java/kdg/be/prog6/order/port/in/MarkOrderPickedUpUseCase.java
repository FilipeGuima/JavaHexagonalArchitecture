package kdg.be.prog6.order.port.in;

import kdg.be.prog6.order.domain.Order;

import java.util.UUID;

public interface MarkOrderPickedUpUseCase {
    Order markPickedUp(UUID orderId);
}
