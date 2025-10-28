package kdg.be.prog6.order.adapter.in;

import kdg.be.prog6.order.domain.Order;
import kdg.be.prog6.order.port.in.RejectOrderCommand;
import kdg.be.prog6.order.port.in.RejectOrderUseCase;
import kdg.be.prog6.order.port.out.LoadOrderPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.Duration;
import java.util.List;

@Component
public class AutoRejectPendingOrdersScheduler {

    private static final Logger log = LoggerFactory.getLogger(AutoRejectPendingOrdersScheduler.class);

    private static final Duration PENDING_MAX_AGE = Duration.ofMinutes(5);

    private final LoadOrderPort loadOrderPort;
    private final RejectOrderUseCase rejectOrderUseCase;

    public AutoRejectPendingOrdersScheduler(LoadOrderPort loadOrderPort, RejectOrderUseCase rejectOrderUseCase) {
        this.loadOrderPort = loadOrderPort;
        this.rejectOrderUseCase = rejectOrderUseCase;
    }

    @Scheduled(fixedDelay = 60_000)
    public void autoRejectStalePendingOrders() {
        Instant cutoff = Instant.now().minus(PENDING_MAX_AGE);
        List<Order> stale = loadOrderPort.loadPendingOrdersOlderThan(cutoff);
        if (stale.isEmpty()) {
            return;
        }
        for (Order o : stale) {
            try {
                rejectOrderUseCase.rejectOrder(new RejectOrderCommand(o.getOrderId().uuid(), "Auto-rejected after 5 minutes without acceptance"));
                log.info("Auto-rejected order {} (restaurant {}) created at {}", o.getOrderId().uuid(), o.getRestaurantId(), o.getCreatedAt());
            } catch (Exception ex) {
                log.warn("Failed to auto-reject order {}: {}", o.getOrderId().uuid(), ex.getMessage());
            }
        }
    }
}
