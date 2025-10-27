package kdg.be.prog6.order.adapter.in.request;

import java.util.UUID;

public record OrderItemDto(UUID dishId, int quantity) {}

