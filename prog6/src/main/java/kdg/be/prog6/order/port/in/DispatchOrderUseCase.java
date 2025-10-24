package kdg.be.prog6.order.port.in;

import kdg.be.prog6.order.domain.Order;

public interface DispatchOrderUseCase {
    Order dispatch(DispatchOrderCommand command);
}
