package kdg.be.prog6.common.events;

import java.time.LocalDateTime;

public interface DomainEvent {
    LocalDateTime occurredAt();
}
