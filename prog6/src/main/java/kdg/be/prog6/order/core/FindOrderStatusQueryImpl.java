package kdg.be.prog6.order.core;

import kdg.be.prog6.order.adapter.in.response.OrderTrackingDto;
import kdg.be.prog6.order.port.in.FindOrderStatusQuery;
import kdg.be.prog6.order.port.out.LoadOrderPort;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class FindOrderStatusQueryImpl implements FindOrderStatusQuery {

    private final LoadOrderPort loadOrderPort;

    public FindOrderStatusQueryImpl(LoadOrderPort loadOrderPort) {
        this.loadOrderPort = loadOrderPort;
    }

    @Override
    public Optional<OrderTrackingDto> findOrderStatus(UUID orderId) {
        return loadOrderPort.loadById(orderId)
                .map(order -> new OrderTrackingDto(
                        order.getOrderId().uuid(),
                        order.getStatus(),
                        order.getRejectionReason(),
                        order.getCourierLocation()
                ));
    }
}
