package kdg.be.prog6.restaurant.core;

import kdg.be.prog6.common.geo.GeocodingPort;
import kdg.be.prog6.restaurant.adapter.in.response.RestaurantDto;
import kdg.be.prog6.restaurant.domain.Dish;
import kdg.be.prog6.restaurant.domain.DishStatus;
import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.port.in.FindRestaurantsQuery;
import kdg.be.prog6.restaurant.port.out.LoadRestaurantPort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class FindRestaurantsQueryImpl implements FindRestaurantsQuery {

    private final LoadRestaurantPort loadRestaurantPort;
    private final GeocodingPort geocodingPort;

    public FindRestaurantsQueryImpl(LoadRestaurantPort loadRestaurantPort, GeocodingPort geocodingPort) {
        this.loadRestaurantPort = loadRestaurantPort;
        this.geocodingPort = geocodingPort;
    }

    @Override
    public List<RestaurantDto> find(Criteria criteria) {
        List<Restaurant> restaurants = loadRestaurantPort.loadAllRestaurants();

        if (criteria.cuisine().isPresent()) {
            var wanted = criteria.cuisine().get();
            restaurants = restaurants.stream()
                    .filter(r -> r.getCuisine() == wanted)
                    .collect(Collectors.toList());
        }

        if (criteria.priceRange().isPresent()) {
            String range = criteria.priceRange().get();
            restaurants = restaurants.stream()
                    .filter(r -> matchesPriceRange(r, range))
                    .collect(Collectors.toList());
        }

        Optional<Double> originLat = criteria.originLat();
        Optional<Double> originLng = criteria.originLng();
        Optional<Double> maxDistanceKm = criteria.maxDistanceKm();
        Optional<Integer> maxEta = criteria.maxEstimatedMinutes();

        if ((maxDistanceKm.isPresent() || maxEta.isPresent()) && originLat.isPresent() && originLng.isPresent()) {
            double oLat = originLat.get();
            double oLng = originLng.get();

            restaurants = restaurants.stream()
                    .filter(r -> {
                        double distance = geocodingPort.geocode(r.getAddress())
                                .map(coords -> haversine(oLat, oLng, coords.latitude(), coords.longitude()))
                                .orElse(Double.MAX_VALUE);
                        if (maxDistanceKm.isPresent() && distance > maxDistanceKm.get()) return false;
                        if (maxEta.isPresent()) {
                            int travel = (int) Math.ceil(distance * 60.0 / 25.0);
                            int prep = (int) Math.ceil(r.getDefaultPreparationTime() != null ? r.getDefaultPreparationTime().toMinutes() : 10);
                            int eta = travel + prep;
                            if (eta > maxEta.get()) return false;
                        }
                        return true;
                    })
                    .collect(Collectors.toList());
        } else if (maxEta.isPresent()) {
            int max = maxEta.get();
            restaurants = restaurants.stream()
                    .filter(r -> {
                        int prep = (int) Math.ceil(r.getDefaultPreparationTime() != null ? r.getDefaultPreparationTime().toMinutes() : 10);
                        return prep <= max;
                    })
                    .collect(Collectors.toList());
        }

        restaurants.sort(Comparator.comparing(Restaurant::getName, String.CASE_INSENSITIVE_ORDER));
        return restaurants.stream().map(RestaurantDtoMapper::toDto).toList();
    }

    private boolean matchesPriceRange(Restaurant r, String range) {
        String normalized = range == null ? "" : range.trim().toLowerCase(Locale.ROOT);
        double avg = averagePublishedDishPrice(r);
        return switch (normalized) {
            case "$", "cheap" -> avg < 10.0;
            case "$$", "moderate" -> avg >= 10.0 && avg <= 20.0;
            case "$$$", "expensive" -> avg > 20.0;
            default -> true;
        };
    }

    private double averagePublishedDishPrice(Restaurant r) {
        List<Dish> published = r.getMenu() == null ? List.of() : r.getMenu().stream()
                .filter(d -> d.getStatus() == DishStatus.PUBLISHED)
                .collect(Collectors.toList());
        if (published.isEmpty()) return 0.0;
        double sum = published.stream()
                .map(Dish::getPrice)
                .filter(p -> p != null)
                .mapToDouble(BigDecimal::doubleValue)
                .sum();
        return sum / published.size();
    }

    private static double haversine(double lat1, double lon1, double lat2, double lon2) {
        double R = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }
}
