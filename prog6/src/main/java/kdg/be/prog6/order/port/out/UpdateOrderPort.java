package kdg.be.prog6.order.port.out;

import kdg.be.prog6.order.domain.Order;

public interface UpdateOrderPort {
    Order update(Order order);
}

