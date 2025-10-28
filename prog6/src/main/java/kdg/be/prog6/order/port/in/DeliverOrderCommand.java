package kdg.be.prog6.order.port.in;

import org.springframework.util.Assert;

import java.util.UUID;

public record DeliverOrderCommand(UUID orderId) {
    public DeliverOrderCommand {
        Assert.notNull(orderId, "orderId is required");
    }
}
