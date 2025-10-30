package kdg.be.prog6.order.port.in;

import kdg.be.prog6.order.adapter.in.response.OrderDto;

import java.util.List;

public interface FindAllOrdersQuery {
    List<OrderDto> findAll();
}
