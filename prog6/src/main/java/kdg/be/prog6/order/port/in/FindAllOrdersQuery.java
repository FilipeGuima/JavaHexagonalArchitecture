package kdg.be.prog6.order.port.in;

import kdg.be.prog6.order.domain.Order;

import java.util.List;

public interface FindAllOrdersQuery {
    List<Order> findAll();
}

