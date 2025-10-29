package kdg.be.prog6.order.port.in;

import java.util.UUID;

public interface EstimateDeliveryTimeQuery {
    Result estimate(UUID restaurantId, double restaurantLat, double restaurantLng, double customerLat, double customerLng);

    record Result(long busynessFactor, double distanceKm, int travelMinutes, int estimatedMinutes) {}
}

