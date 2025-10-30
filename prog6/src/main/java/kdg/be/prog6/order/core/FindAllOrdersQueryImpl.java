package kdg.be.prog6.order.core;

import kdg.be.prog6.order.adapter.in.response.OrderDto;
import kdg.be.prog6.order.port.in.FindAllOrdersQuery;
import kdg.be.prog6.order.port.out.LoadOrderPort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FindAllOrdersQueryImpl implements FindAllOrdersQuery {

    private final LoadOrderPort loadOrderPort;

    public FindAllOrdersQueryImpl(LoadOrderPort loadOrderPort) {
        this.loadOrderPort = loadOrderPort;
    }

    @Override
    public List<OrderDto> findAll() {
        return loadOrderPort.loadAllOrders().stream().map(OrderDtoMapper::toDto).toList();
    }
}
