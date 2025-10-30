package kdg.be.prog6.order.adapter.in;

import kdg.be.prog6.order.port.in.AutoRejectStaleOrdersUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class AutoRejectPendingOrdersScheduler {

    private static final Logger log = LoggerFactory.getLogger(AutoRejectPendingOrdersScheduler.class);

    private final AutoRejectStaleOrdersUseCase autoRejectStaleOrdersUseCase;

    public AutoRejectPendingOrdersScheduler(AutoRejectStaleOrdersUseCase autoRejectStaleOrdersUseCase) {
        this.autoRejectStaleOrdersUseCase = autoRejectStaleOrdersUseCase;
    }

    @Scheduled(fixedDelay = 60_000)
    public void autoRejectStalePendingOrders() {
        log.debug("Running autoRejectStalePendingOrders scheduler");
        autoRejectStaleOrdersUseCase.autoRejectStalePendingOrders();
    }
}
