package kdg.be.prog6.order.core;

import kdg.be.prog6.order.adapter.in.response.OrderDto;
import kdg.be.prog6.order.domain.Order;
import kdg.be.prog6.order.domain.exceptions.OrderNotFoundException;
import kdg.be.prog6.order.port.in.MarkOrderDeliveredUseCase;
import kdg.be.prog6.order.port.out.LoadOrderPort;
import kdg.be.prog6.order.port.out.SaveOrderPort;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class MarkOrderDeliveredUseCaseImpl implements MarkOrderDeliveredUseCase {

    private final LoadOrderPort loadOrderPort;
    private final SaveOrderPort saveOrderPort;
    private final ApplicationEventPublisher eventPublisher;

    public MarkOrderDeliveredUseCaseImpl(LoadOrderPort loadOrderPort,
                                         SaveOrderPort saveOrderPort,
                                         ApplicationEventPublisher eventPublisher) {
        this.loadOrderPort = loadOrderPort;
        this.saveOrderPort = saveOrderPort;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public OrderDto markDelivered(UUID orderId) {
        Order order = loadOrderPort.loadById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderId));
        order.markDelivered();
        saveOrderPort.save(order);
        order.getDomainEvents().forEach(eventPublisher::publishEvent);
        order.getDomainEvents().clear();
        return OrderDtoMapper.toDto(order);
    }
}
