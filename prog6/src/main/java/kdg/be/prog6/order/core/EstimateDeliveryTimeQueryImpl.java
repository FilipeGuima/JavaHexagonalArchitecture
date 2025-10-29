package kdg.be.prog6.order.core;

import kdg.be.prog6.order.port.in.EstimateDeliveryTimeQuery;
import kdg.be.prog6.order.port.out.LoadOrderPort;
import kdg.be.prog6.order.port.out.LoadRestaurantInfoPort;
import org.springframework.stereotype.Service;

import static java.lang.Math.*;

@Service
public class EstimateDeliveryTimeQueryImpl implements EstimateDeliveryTimeQuery {

    private final LoadOrderPort loadOrderPort;
    private final LoadRestaurantInfoPort restaurantInfoPort;

    public EstimateDeliveryTimeQueryImpl(LoadOrderPort loadOrderPort, LoadRestaurantInfoPort restaurantInfoPort) {
        this.loadOrderPort = loadOrderPort;
        this.restaurantInfoPort = restaurantInfoPort;
    }

    @Override
    public Result estimate(java.util.UUID restaurantId, double restaurantLat, double restaurantLng, double customerLat, double customerLng) {
        long acceptedCount = loadOrderPort.countAcceptedByRestaurant(restaurantId);
        long busynessFactor = Math.max(1, acceptedCount); \

        double distanceKm = haversine(restaurantLat, restaurantLng, customerLat, customerLng);

        int travelMinutes = (int) ceil(distanceKm * 60.0 / 25.0);

        int prepMinutes = restaurantInfoPort.findDefaultPreparationMinutes(restaurantId)
                .orElse(10);

        int estimated = (int) ceil((travelMinutes + prepMinutes) * (double) busynessFactor);

        return new Result(busynessFactor, distanceKm, travelMinutes, estimated);
    }

    private static double haversine(double lat1, double lon1, double lat2, double lon2) {
        double R = 6371.0;
        double dLat = toRadians(lat2 - lat1);
        double dLon = toRadians(lon2 - lon1);
        double a = sin(dLat / 2) * sin(dLat / 2) + cos(toRadians(lat1)) * cos(toRadians(lat2)) * sin(dLon / 2) * sin(dLon / 2);
        double c = 2 * atan2(sqrt(a), sqrt(1 - a));
        return R * c;
    }
}
