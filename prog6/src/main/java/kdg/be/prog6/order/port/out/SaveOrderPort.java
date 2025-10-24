package kdg.be.prog6.order.port.out;

import kdg.be.prog6.order.domain.Order;

public interface SaveOrderPort {
    Order save(Order order);
}
