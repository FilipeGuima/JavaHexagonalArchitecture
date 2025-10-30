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
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import kdg.be.prog6.common.events.PriceRangeCriteriaUpdatedEvent;
import kdg.be.prog6.common.port.out.PriceCriteriaSnapshotStore;

@Service
public class FindRestaurantsQueryImpl implements FindRestaurantsQuery {

    private final LoadRestaurantPort loadRestaurantPort;
    private final GeocodingPort geocodingPort;
    private final PriceCriteriaSnapshotStore priceCriteriaSnapshotStore;

    public FindRestaurantsQueryImpl(LoadRestaurantPort loadRestaurantPort, GeocodingPort geocodingPort, PriceCriteriaSnapshotStore priceCriteriaSnapshotStore) {
        this.loadRestaurantPort = loadRestaurantPort;
        this.geocodingPort = geocodingPort;
        this.priceCriteriaSnapshotStore = priceCriteriaSnapshotStore;
    }

    @Override
    public List<RestaurantDto> find(Criteria criteria) {
        final PriceRangeCriteriaUpdatedEvent priceRules = priceCriteriaSnapshotStore.loadLatestSnapshot();

        List<Restaurant> restaurants = loadRestaurantPort.loadAllRestaurants();

        if (criteria.cuisine().isPresent()) {
            var wanted = criteria.cuisine().get();
            restaurants = restaurants.stream()
                    .filter(r -> r.getCuisine() == wanted)
                    .toList();
        }

        if (criteria.priceRange().isPresent()) {
            String requested = criteria.priceRange().get();
            restaurants = restaurants.stream()
                    .filter(r -> matchesPriceRange(r, requested, priceRules))
                    .toList();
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
                        String full = formatAddress(r);
                        double distance = geocodingPort.geocode(full)
                                .map(coords -> haversine(oLat, oLng, coords.latitude(), coords.longitude()))
                                .orElse(Double.MAX_VALUE);
                        if (maxDistanceKm.isPresent() && distance > maxDistanceKm.get()) return false;
                        if (maxEta.isPresent()) {
                            int travel = (int) Math.ceil(distance * 60.0 / 25.0);
                            int prep = (int) Math.ceil(r.getDefaultPreparationTime() != null ? r.getDefaultPreparationTime().toMinutes() : 10);
                            int eta = travel + prep;
                            return eta <= maxEta.get();
                        }
                        return true;
                    })
                    .toList();
        } else if (maxEta.isPresent()) {
            int max = maxEta.get();
            restaurants = restaurants.stream()
                    .filter(r -> {
                        int prep = (int) Math.ceil(r.getDefaultPreparationTime() != null ? r.getDefaultPreparationTime().toMinutes() : 10);
                        return prep <= max;
                    })
                    .toList();
        }

        restaurants.sort(Comparator.comparing(Restaurant::getName, String.CASE_INSENSITIVE_ORDER));
        return restaurants.stream().map(RestaurantDtoMapper::toDto).toList();
    }

    private static String formatAddress(Restaurant r) {
        var a = r.getAddress();
        if (a == null) return "";
        StringBuilder sb = new StringBuilder();
        if (a.street() != null) sb.append(a.street());
        if (a.houseNumber() != null) sb.append(" ").append(a.houseNumber());
        if (a.postalCode() != null || a.city() != null) {
            sb.append(", ");
            if (a.postalCode() != null) sb.append(a.postalCode()).append(" ");
            if (a.city() != null) sb.append(a.city());
        }
        if (a.country() != null) sb.append(", ").append(a.country());
        return sb.toString();
    }

    private boolean matchesPriceRange(Restaurant r, String requestedRange, PriceRangeCriteriaUpdatedEvent rules) {
        if (rules == null || rules.definitions() == null || rules.definitions().isEmpty()) return true;

        double avg = averagePublishedDishPrice(r);
        String actualCategory = classify(BigDecimal.valueOf(avg), rules.definitions());

        if (requestedRange == null || requestedRange.isBlank()) return true;
        String normalizedReq = normalizeKey(requestedRange);

        if (requestedRange.contains("€")) {
            int euros = requestedRange.replaceAll("[^€]", "").length();
            String nthKey = nthCategoryKeyByMin(rules, euros);
            return equalsNormalized(actualCategory, nthKey);
        }

        return equalsNormalized(actualCategory, normalizedReq);
    }

    private String classify(BigDecimal price, Map<String, PriceRangeCriteriaUpdatedEvent.PriceRangeBoundary> definitions) {
        if (price == null || definitions == null || definitions.isEmpty()) return "";
        for (var e : definitions.entrySet()) {
            var b = e.getValue();
            boolean geMin = b.min() == null || price.compareTo(b.min()) >= 0;
            boolean leMax = b.max() == null || price.compareTo(b.max()) <= 0;
            if (geMin && leMax) return normalizeKey(e.getKey());
        }
        return "";
    }

    private String nthCategoryKeyByMin(PriceRangeCriteriaUpdatedEvent rules, int n) {
        if (n <= 0) return "";
        return rules.definitions().entrySet().stream()
                .sorted(Comparator.comparing(e -> e.getValue().min(), (a, b) -> {
                    if (a == null && b == null) return 0;
                    if (a == null) return -1;
                    if (b == null) return 1;
                    return a.compareTo(b);
                }))
                .skip(n - 1L)
                .map(e -> normalizeKey(e.getKey()))
                .findFirst()
                .orElse("");
    }

    private static boolean equalsNormalized(String a, String b) {
        return normalizeKey(a).equals(normalizeKey(b));
    }

    private static String normalizeKey(String key) {
        return key == null ? "" : key.trim().toLowerCase(Locale.ROOT);
    }

    private double averagePublishedDishPrice(Restaurant r) {
        List<Dish> published = r.getMenu() == null ? List.of() : r.getMenu().stream()
                .filter(d -> d.getStatus() == DishStatus.PUBLISHED)
                .toList();
        if (published.isEmpty()) return 0.0;
        double sum = published.stream()
                .map(Dish::getPrice)
                .filter(java.util.Objects::nonNull)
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
