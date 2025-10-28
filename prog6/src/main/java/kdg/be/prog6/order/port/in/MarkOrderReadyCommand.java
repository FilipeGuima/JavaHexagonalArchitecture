package kdg.be.prog6.order.port.in;

import org.springframework.util.Assert;

import java.util.UUID;

public record MarkOrderReadyCommand(
        UUID orderId
) {
    public MarkOrderReadyCommand {
        Assert.notNull(orderId, "orderId is required");
    }
}
