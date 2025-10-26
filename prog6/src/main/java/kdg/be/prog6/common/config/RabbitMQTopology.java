package kdg.be.prog6.common.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQTopology {

    public static final String KDG_EVENTS_EXCHANGE = "kdg.events";

    public static final String ORDER_ACCEPTED_ROUTING = "restaurant.*.order.accepted.v1";
    public static final String ORDER_READY_ROUTING = "restaurant.*.order.ready.v1";

    public static final String ORDER_PICKED_UP_ROUTING = "delivery.*.order.pickedup.v1";
    public static final String ORDER_DELIVERED_ROUTING = "delivery.*.order.delivered.v1";
    public static final String ORDER_LOCATION_ROUTING = "delivery.*.order.location.v1";

    public static final String ORDER_PICKED_UP_QUEUE = "order.pickedup.q";
    public static final String ORDER_DELIVERED_QUEUE = "order.delivered.q";
    public static final String ORDER_LOCATION_QUEUE = "order.location.q";

    @Bean
    public TopicExchange kdgEventsExchange() {
        return ExchangeBuilder.topicExchange(KDG_EVENTS_EXCHANGE)
                .durable(true)
                .build();
    }

    @Bean
    public Queue orderPickedUpQueue() {
        return QueueBuilder.durable(ORDER_PICKED_UP_QUEUE).build();
    }

    @Bean
    public Queue orderDeliveredQueue() {
        return QueueBuilder.durable(ORDER_DELIVERED_QUEUE).build();
    }

    @Bean
    public Queue orderLocationQueue() {
        return QueueBuilder.durable(ORDER_LOCATION_QUEUE).build();
    }

    @Bean
    public Binding pickedUpBinding(TopicExchange kdgEventsExchange, Queue orderPickedUpQueue) {
        return BindingBuilder.bind(orderPickedUpQueue)
                .to(kdgEventsExchange)
                .with(ORDER_PICKED_UP_ROUTING);
    }

    @Bean
    public Binding deliveredBinding(TopicExchange kdgEventsExchange, Queue orderDeliveredQueue) {
        return BindingBuilder.bind(orderDeliveredQueue)
                .to(kdgEventsExchange)
                .with(ORDER_DELIVERED_ROUTING);
    }

    @Bean
    public Binding locationBinding(TopicExchange kdgEventsExchange, Queue orderLocationQueue) {
        return BindingBuilder.bind(orderLocationQueue)
                .to(kdgEventsExchange)
                .with(ORDER_LOCATION_ROUTING);
    }
}
