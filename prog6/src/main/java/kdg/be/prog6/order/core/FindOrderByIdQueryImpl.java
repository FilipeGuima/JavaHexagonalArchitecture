package kdg.be.prog6.order.core;

import kdg.be.prog6.order.adapter.in.response.OrderDto;
import kdg.be.prog6.order.port.in.FindOrderByIdQuery;
import kdg.be.prog6.order.port.out.LoadOrderPort;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class FindOrderByIdQueryImpl implements FindOrderByIdQuery {

    private final LoadOrderPort loadOrderPort;

    public FindOrderByIdQueryImpl(LoadOrderPort loadOrderPort) {
        this.loadOrderPort = loadOrderPort;
    }

    @Override
    public Optional<OrderDto> findById(UUID orderId) {
        return loadOrderPort.loadById(orderId).map(OrderDtoMapper::toDto);
    }
}
