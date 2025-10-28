package kdg.be.prog6.order.port.in;

import org.springframework.util.Assert;

import java.util.UUID;

public record RejectOrderCommand(
        UUID orderId,
        String reason
) {
    public RejectOrderCommand {
        Assert.notNull(orderId, "orderId is required");
        Assert.hasText(reason, "reason must not be blank");
    }
}
