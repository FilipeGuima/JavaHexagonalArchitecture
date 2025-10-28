package kdg.be.prog6.order.port.in;

import org.springframework.util.Assert;

import java.util.UUID;

public record AcceptOrderCommand(
        UUID orderId
) {
    public AcceptOrderCommand {
        Assert.notNull(orderId, "orderId is required");
    }
}
