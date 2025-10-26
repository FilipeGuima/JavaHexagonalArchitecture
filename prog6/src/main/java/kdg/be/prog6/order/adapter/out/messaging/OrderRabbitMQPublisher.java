package kdg.be.prog6.order.adapter.out.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import kdg.be.prog6.common.config.RabbitMQTopology;
import kdg.be.prog6.common.events.OrderAcceptedEvent;
import kdg.be.prog6.common.events.OrderReadyForPickupEvent;
import kdg.be.prog6.order.adapter.out.messaging.dto.OrderAcceptedMessage;
import kdg.be.prog6.order.adapter.out.messaging.dto.OrderReadyMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class OrderRabbitMQPublisher {
    private static final Logger log = LoggerFactory.getLogger(OrderRabbitMQPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    private static final String EXCHANGE_NAME = RabbitMQTopology.KDG_EVENTS_EXCHANGE;

    public OrderRabbitMQPublisher(RabbitTemplate rabbitTemplate, ObjectMapper objectMapper) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    @EventListener
    public void handleOrderAccepted(OrderAcceptedEvent internalEvent) {
        String routingKey = "restaurant." + internalEvent.restaurantId() + ".order.accepted.v1";
        var dto = new OrderAcceptedMessage(
                UUID.randomUUID(),
                internalEvent.eventPit(),
                internalEvent.restaurantId(),
                internalEvent.orderId(),
                OrderAcceptedMessage.AddressDto.fromDomain(internalEvent.pickupAddress()),
                OrderAcceptedMessage.CoordinatesDto.fromDomain(internalEvent.pickupCoordinates()),
                OrderAcceptedMessage.AddressDto.fromDomain(internalEvent.dropoffAddress()),
                OrderAcceptedMessage.CoordinatesDto.fromDomain(internalEvent.dropoffCoordinates())
        );
        sendMessage(EXCHANGE_NAME, routingKey, dto, internalEvent.orderId());
    }

    @EventListener
    public void handleOrderReady(OrderReadyForPickupEvent internalEvent) {
        String routingKey = "restaurant." + internalEvent.restaurantId() + ".order.ready.v1";
        var dto = new OrderReadyMessage(
                UUID.randomUUID(),
                internalEvent.eventPit(),
                internalEvent.restaurantId(),
                internalEvent.orderId()
        );
        sendMessage(EXCHANGE_NAME, routingKey, dto, internalEvent.orderId());
    }

    private void sendMessage(String exchange, String routingKey, Object dto, UUID orderId) {
        try {
            String payload = objectMapper.writeValueAsString(dto);
            MessagePostProcessor postProcessor = message -> {
                MessageProperties props = message.getMessageProperties();
                props.setContentType(MessageProperties.CONTENT_TYPE_JSON);
                props.setContentEncoding("utf-8");
                return message;
            };
            rabbitTemplate.convertAndSend(exchange, routingKey, payload, postProcessor);
            log.info("Published message to exchange='{}', routingKey='{}' for orderId='{}'", exchange, routingKey, orderId);
        } catch (Exception e) {
            log.error("Failed to publish message for orderId='{}' to exchange='{}', routingKey='{}'", orderId, exchange, routingKey, e);
        }
    }
}
