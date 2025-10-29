package kdg.be.prog6.common.events.payload;

import java.time.LocalTime;

public record TimeRangePayload(LocalTime open, LocalTime close) {
}

