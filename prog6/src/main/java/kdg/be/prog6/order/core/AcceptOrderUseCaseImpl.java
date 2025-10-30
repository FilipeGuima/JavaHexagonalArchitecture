package kdg.be.prog6.order.core;

import kdg.be.prog6.order.adapter.in.response.OrderDto;
import kdg.be.prog6.order.domain.Order;
import kdg.be.prog6.order.domain.exceptions.OrderNotFoundException;
import kdg.be.prog6.order.port.in.AcceptOrderCommand;
import kdg.be.prog6.order.port.in.AcceptOrderUseCase;
import kdg.be.prog6.order.port.out.LoadOrderPort;
import kdg.be.prog6.order.port.out.SaveOrderPort;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AcceptOrderUseCaseImpl implements AcceptOrderUseCase {

    private final LoadOrderPort loadOrderPort;
    private final SaveOrderPort saveOrderPort;

    private final ApplicationEventPublisher eventPublisher;

    public AcceptOrderUseCaseImpl(LoadOrderPort loadOrderPort,
                                  SaveOrderPort saveOrderPort,
                                  ApplicationEventPublisher eventPublisher) {
        this.loadOrderPort = loadOrderPort;
        this.saveOrderPort = saveOrderPort;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public OrderDto acceptOrder(AcceptOrderCommand command) {
        Order order = loadOrderPort.loadById(command.orderId())
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + command.orderId()));
        order.accept();
        saveOrderPort.save(order);
        order.getDomainEvents().forEach(eventPublisher::publishEvent);
        order.getDomainEvents().clear();
        return OrderDtoMapper.toDto(order);
    }
}
