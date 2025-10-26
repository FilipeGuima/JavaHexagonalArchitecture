package kdg.be.prog6.order.adapter.in;

import kdg.be.prog6.common.config.RabbitMQTopology;
import kdg.be.prog6.order.adapter.in.messaging.dto.OrderDeliveredMessage;
import kdg.be.prog6.order.adapter.in.messaging.dto.OrderLocationMessage;
import kdg.be.prog6.order.adapter.in.messaging.dto.OrderPickedUpMessage;
import kdg.be.prog6.order.port.in.MarkOrderDeliveredUseCase;
import kdg.be.prog6.order.port.in.MarkOrderPickedUpUseCase;
import kdg.be.prog6.order.port.in.UpdateOrderLocationUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
public class DeliveryEventListener {

    private static final Logger log = LoggerFactory.getLogger(DeliveryEventListener.class);

    private final MarkOrderPickedUpUseCase markOrderPickedUpUseCase;
    private final MarkOrderDeliveredUseCase markOrderDeliveredUseCase;
    private final UpdateOrderLocationUseCase updateOrderLocationUseCase;

    public DeliveryEventListener(MarkOrderPickedUpUseCase markOrderPickedUpUseCase,
                                 MarkOrderDeliveredUseCase markOrderDeliveredUseCase,
                                 UpdateOrderLocationUseCase updateOrderLocationUseCase) {
        this.markOrderPickedUpUseCase = markOrderPickedUpUseCase;
        this.markOrderDeliveredUseCase = markOrderDeliveredUseCase;
        this.updateOrderLocationUseCase = updateOrderLocationUseCase;
    }

    @RabbitListener(queues = RabbitMQTopology.ORDER_PICKED_UP_QUEUE)
    @Transactional
    public void onPickedUp(@Payload OrderPickedUpMessage message) {
        UUID orderId = message.orderId();
        log.info("[DeliveryEventListener] PickedUp received for orderId={}", orderId);
        try {
            markOrderPickedUpUseCase.markPickedUp(orderId);
            log.info("[DeliveryEventListener] Marked order as picked up: {}", orderId);
        } catch (RuntimeException e) {
            log.error("[DeliveryEventListener] Failed to mark picked up for orderId={}: {}", orderId, e.getMessage(), e);
            throw e;
        }
    }

    @RabbitListener(queues = RabbitMQTopology.ORDER_DELIVERED_QUEUE)
    @Transactional
    public void onDelivered(@Payload OrderDeliveredMessage message) {
        UUID orderId = message.orderId();
        log.info("[DeliveryEventListener] Delivered received for orderId={}", orderId);
        try {
            markOrderDeliveredUseCase.markDelivered(orderId);
            log.info("[DeliveryEventListener] Marked order as delivered: {}", orderId);
        } catch (RuntimeException e) {
            log.error("[DeliveryEventListener] Failed to mark delivered for orderId={}: {}", orderId, e.getMessage(), e);
            throw e;
        }
    }

    @RabbitListener(queues = RabbitMQTopology.ORDER_LOCATION_QUEUE)
    public void onLocation(@Payload OrderLocationMessage message) {
        UUID orderId = message.orderId();
        var loc = message.location();
        log.info("[DeliveryEventListener] Location received for orderId={} lat={}, lng={}", orderId, loc != null ? loc.lat() : null, loc != null ? loc.lng() : null);
        if (loc == null) return;
        try {
            updateOrderLocationUseCase.updateLocation(orderId, loc.lat(), loc.lng());
            log.info("[DeliveryEventListener] Updated location for orderId={}", orderId);
        } catch (RuntimeException e) {
            log.error("[DeliveryEventListener] Failed to update location for orderId={}: {}", orderId, e.getMessage(), e);
            throw e;
        }
    }
}

