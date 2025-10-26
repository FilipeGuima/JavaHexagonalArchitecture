package kdg.be.prog6.order.core;

import kdg.be.prog6.order.domain.Order;
import kdg.be.prog6.order.domain.exceptions.OrderNotFoundException;
import kdg.be.prog6.order.port.in.DispatchOrderCommand;
import kdg.be.prog6.order.port.in.DispatchOrderUseCase;
import kdg.be.prog6.order.port.out.LoadOrderPort;
import kdg.be.prog6.order.port.out.UpdateOrderPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DispatchOrderUseCaseImpl implements DispatchOrderUseCase {

    private final LoadOrderPort loadOrderPort;
    private final List<UpdateOrderPort> updateOrderPorts;

    public DispatchOrderUseCaseImpl(LoadOrderPort loadOrderPort, List<UpdateOrderPort> updateOrderPorts) {
        this.loadOrderPort = loadOrderPort;
        this.updateOrderPorts = updateOrderPorts;
    }

    @Override
    @Transactional
    public Order dispatch(DispatchOrderCommand command) {
        Order order = loadOrderPort.loadById(command.orderId())
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + command.orderId()));
        order.markPickedUp();
        updateOrderPorts.forEach(port -> port.update(order));
        return order;
    }
}
