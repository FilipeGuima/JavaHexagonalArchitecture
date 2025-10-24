package kdg.be.prog6.order.port.in;

import java.util.UUID;

public record MarkOrderReadyCommand(
        UUID orderId
) {
}

