package kdg.be.prog6.order.port.in;

import kdg.be.prog6.order.adapter.in.response.OrderDto;

public interface MarkOrderReadyUseCase {
    OrderDto markReady(MarkOrderReadyCommand command);
}
