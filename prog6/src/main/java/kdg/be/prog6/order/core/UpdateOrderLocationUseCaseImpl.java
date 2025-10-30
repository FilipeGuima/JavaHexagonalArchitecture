package kdg.be.prog6.order.core;

import kdg.be.prog6.common.Coordinates;
import kdg.be.prog6.order.domain.Order;
import kdg.be.prog6.order.domain.exceptions.OrderNotFoundException;
import kdg.be.prog6.order.port.in.UpdateOrderLocationUseCase;
import kdg.be.prog6.order.port.out.LoadOrderPort;
import kdg.be.prog6.order.port.out.SaveOrderPort;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UpdateOrderLocationUseCaseImpl implements UpdateOrderLocationUseCase {

    private final LoadOrderPort loadOrderPort;
    private final SaveOrderPort saveOrderPort;
    private final ApplicationEventPublisher eventPublisher;

    public UpdateOrderLocationUseCaseImpl(LoadOrderPort loadOrderPort,
                                          SaveOrderPort saveOrderPort,
                                          ApplicationEventPublisher eventPublisher) {
        this.loadOrderPort = loadOrderPort;
        this.saveOrderPort = saveOrderPort;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public Order updateLocation(UUID orderId, double lat, double lng) {
        Order order = loadOrderPort.loadById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderId));
        order.updateCourierLocation(new Coordinates(lat, lng));
        saveOrderPort.save(order);
        order.getDomainEvents().forEach(eventPublisher::publishEvent);
        order.getDomainEvents().clear();
        return order;
    }
}
