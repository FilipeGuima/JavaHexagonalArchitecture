package kdg.be.prog6.order.core;

import kdg.be.prog6.order.domain.Order;
import kdg.be.prog6.order.port.in.PlaceOrderCommand;
import kdg.be.prog6.order.port.in.PlaceOrderUseCase;
import kdg.be.prog6.order.port.out.UpdateOrderPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PlaceOrderUseCaseImpl implements PlaceOrderUseCase {

    private final List<UpdateOrderPort> updateOrderPorts;

    public PlaceOrderUseCaseImpl(List<UpdateOrderPort> updateOrderPorts) {
        this.updateOrderPorts = updateOrderPorts;
    }

    @Override
    @Transactional
    public Order placeOrder(PlaceOrderCommand command) {
        Order newOrder = Order.create(
                command.restaurantId(),
                command.pickupAddress(),
                command.pickupCoordinates(),
                command.dropoffAddress(),
                command.dropoffCoordinates()
        );

        updateOrderPorts.forEach(port -> port.update(newOrder));
        return newOrder;
    }
}

