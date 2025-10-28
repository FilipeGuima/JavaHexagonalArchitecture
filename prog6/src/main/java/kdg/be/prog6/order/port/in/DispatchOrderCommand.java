package kdg.be.prog6.order.port.in;

import org.springframework.util.Assert;

import java.util.UUID;

public record DispatchOrderCommand(UUID orderId) {
    public DispatchOrderCommand {
        Assert.notNull(orderId, "orderId is required");
    }
}
