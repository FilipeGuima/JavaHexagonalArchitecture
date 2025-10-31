package kdg.be.prog6.restaurant.core;

import kdg.be.prog6.common.Address;
import kdg.be.prog6.common.Coordinates;
import kdg.be.prog6.common.geo.GeocodingPort;
import kdg.be.prog6.restaurant.adapter.in.response.OwnerRestaurantDto;
import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.domain.exceptions.OwnerAlreadyHasRestaurantException;
import kdg.be.prog6.restaurant.port.in.OpenRestaurantCommand;
import kdg.be.prog6.restaurant.port.in.OpenRestaurantUseCase;
import kdg.be.prog6.restaurant.port.out.LoadRestaurantPort;
import kdg.be.prog6.restaurant.port.out.SaveRestaurantPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OpenRestaurantUseCaseImpl implements OpenRestaurantUseCase {
    private final Logger logger = LoggerFactory.getLogger(OpenRestaurantUseCaseImpl.class);

    private final SaveRestaurantPort saveRestaurantPort;
    private final ApplicationEventPublisher eventPublisher;
    private final LoadRestaurantPort loadRestaurantPort;
    private final GeocodingPort geocodingPort;

    public OpenRestaurantUseCaseImpl(SaveRestaurantPort saveRestaurantPort,
                                     ApplicationEventPublisher eventPublisher,
                                     LoadRestaurantPort loadRestaurantPort,
                                     GeocodingPort geocodingPort) {
        this.saveRestaurantPort = saveRestaurantPort;
        this.eventPublisher = eventPublisher;
        this.loadRestaurantPort = loadRestaurantPort;
        this.geocodingPort = geocodingPort;
    }

    @Override
    @Transactional
    public OwnerRestaurantDto openRestaurant(OpenRestaurantCommand command) {

        if (loadRestaurantPort.loadByOwnerId(command.ownerId()).isPresent()) {
            throw new OwnerAlreadyHasRestaurantException(command.ownerId());
        }

        String fullAddressStr = formatAddress(command.fullAddress());
        Coordinates coordinates = geocodingPort.geocode(fullAddressStr).orElse(null);

        Restaurant restaurant = Restaurant.create(
                command.ownerId(),
                command.fullAddress(),
                coordinates,
                command.cuisine(),
                command.name(),
                command.pictureUrls(),
                command.contactEmail(),
                command.openingHours(),
                command.defaultPreparationTime()
        );


        saveRestaurantPort.update(restaurant);
        restaurant.getDomainEvents().forEach(eventPublisher::publishEvent);
        restaurant.getDomainEvents().clear();

        logger.info("Opened new restaurant: {}", restaurant.getName());

        return OwnerRestaurantDtoMapper.toDto(restaurant);
    }

    private String formatAddress(Address a) {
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
}