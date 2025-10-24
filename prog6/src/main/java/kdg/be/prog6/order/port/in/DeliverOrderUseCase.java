package kdg.be.prog6.order.port.in;

import kdg.be.prog6.order.domain.Order;

public interface DeliverOrderUseCase {
    Order deliver(DeliverOrderCommand command);
}
