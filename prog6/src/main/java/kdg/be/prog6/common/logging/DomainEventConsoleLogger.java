package kdg.be.prog6.common.logging;

import kdg.be.prog6.common.events.DomainEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class DomainEventConsoleLogger {
    private static final Logger log = LoggerFactory.getLogger(DomainEventConsoleLogger.class);

    @EventListener
    public void onDomainEvent(DomainEvent event) {
        log.info("[DomainEvent] {}", event);
    }
}

