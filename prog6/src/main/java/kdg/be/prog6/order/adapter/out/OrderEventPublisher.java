package kdg.be.prog6.order.adapter.out;

import kdg.be.prog6.order.domain.Order;
import kdg.be.prog6.order.port.out.UpdateOrderPort;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class OrderEventPublisher implements UpdateOrderPort {

    private final ApplicationEventPublisher applicationEventPublisher;

    public OrderEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    public Order publish(Order order) {
        order.getDomainEvents().forEach(applicationEventPublisher::publishEvent);
        order.getDomainEvents().clear();
        return order;
    }

    @Override
    public Order update(Order order) {
        return publish(order);
    }
}
