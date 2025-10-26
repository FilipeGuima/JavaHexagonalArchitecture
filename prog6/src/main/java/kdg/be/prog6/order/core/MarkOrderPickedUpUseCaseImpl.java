package kdg.be.prog6.order.core;

import kdg.be.prog6.order.domain.Order;
import kdg.be.prog6.order.domain.exceptions.OrderNotFoundException;
import kdg.be.prog6.order.port.in.MarkOrderPickedUpUseCase;
import kdg.be.prog6.order.port.out.LoadOrderPort;
import kdg.be.prog6.order.port.out.UpdateOrderPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class MarkOrderPickedUpUseCaseImpl implements MarkOrderPickedUpUseCase {

    private final LoadOrderPort loadOrderPort;
    private final List<UpdateOrderPort> updateOrderPorts;

    public MarkOrderPickedUpUseCaseImpl(LoadOrderPort loadOrderPort, List<UpdateOrderPort> updateOrderPorts) {
        this.loadOrderPort = loadOrderPort;
        this.updateOrderPorts = updateOrderPorts;
    }

    @Override
    @Transactional
    public Order markPickedUp(UUID orderId) {
        Order order = loadOrderPort.loadById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderId));
        order.markPickedUp();
        updateOrderPorts.forEach(port -> port.update(order));
        return order;
    }
}
