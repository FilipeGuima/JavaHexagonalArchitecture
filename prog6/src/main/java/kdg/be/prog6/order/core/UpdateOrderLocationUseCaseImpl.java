package kdg.be.prog6.order.core;

import kdg.be.prog6.common.Coordinates;
import kdg.be.prog6.order.domain.Order;
import kdg.be.prog6.order.domain.exceptions.OrderNotFoundException;
import kdg.be.prog6.order.port.in.UpdateOrderLocationUseCase;
import kdg.be.prog6.order.port.out.LoadOrderPort;
import kdg.be.prog6.order.port.out.UpdateOrderPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class UpdateOrderLocationUseCaseImpl implements UpdateOrderLocationUseCase {

    private final LoadOrderPort loadOrderPort;
    private final List<UpdateOrderPort> updateOrderPorts;

    public UpdateOrderLocationUseCaseImpl(LoadOrderPort loadOrderPort, List<UpdateOrderPort> updateOrderPorts) {
        this.loadOrderPort = loadOrderPort;
        this.updateOrderPorts = updateOrderPorts;
    }

    @Override
    @Transactional
    public Order updateLocation(UUID orderId, double lat, double lng) {
        Order order = loadOrderPort.loadById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderId));
        order.updateCourierLocation(new Coordinates(lat, lng));
        updateOrderPorts.forEach(port -> port.update(order));
        return order;
    }
}

