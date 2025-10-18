package kdg.be.prog6.restaurant.adapter.in;

import kdg.be.prog6.restaurant.adapter.in.response.RestaurantDto;
import kdg.be.prog6.restaurant.adapter.in.request.OpenRestaurantRequest;
import kdg.be.prog6.restaurant.core.FindAllRestaurantsUseCaseImpl;
import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.domain.exceptions.OwnerNotFoundException;
import kdg.be.prog6.restaurant.port.in.FindAllRestaurantsPort;
import kdg.be.prog6.restaurant.port.in.OpenRestaurantCommand;
import kdg.be.prog6.restaurant.port.in.OpenRestaurantUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

@RestController
public class RestaurantController {

    private final OpenRestaurantUseCase openRestaurantUseCase;
    private final FindAllRestaurantsPort findAllRestaurantsPort;

    public RestaurantController(OpenRestaurantUseCase openRestaurantUseCase, FindAllRestaurantsPort findAllRestaurantsPort) {
        this.openRestaurantUseCase = openRestaurantUseCase;
        this.findAllRestaurantsPort = findAllRestaurantsPort;
    }

    @PostMapping("/restaurants")
    public ResponseEntity<RestaurantDto> openRestaurant(@RequestBody OpenRestaurantRequest request) throws OwnerNotFoundException {
        OpenRestaurantCommand command = new OpenRestaurantCommand(
                request.ownerId(),
                request.name(),
                request.fullAddress(),
                request.contactEmail(),
                request.pictureUrls(),
                Duration.ofMinutes(request.defaultPreparationTimeInMinutes()),
                request.cuisine(),
                request.openingHours()
        );

        Restaurant restaurant = this.openRestaurantUseCase.openRestaurant(command);

        return ResponseEntity.ok(new RestaurantDto(
                        restaurant.getRestaurantId().uuid(),
                        restaurant.getName(),
                        restaurant.getAddress(),
                        restaurant.getUrl(),
                        restaurant.getDefaultPreparationTime(),
                        restaurant.getCuisine(),
                        restaurant.getOpeningHours()
                )
        );
    }

    @GetMapping("/restaurants")
    public ResponseEntity<List<RestaurantDto>> findAll() {
        List<RestaurantDto> restaurantDtos = this.findAllRestaurantsPort.findAll().stream()
                .map(restaurant -> new RestaurantDto(
                        restaurant.getRestaurantId().uuid(),
                        restaurant.getName(),
                        restaurant.getAddress(),
                        restaurant.getUrl(),
                        restaurant.getDefaultPreparationTime(),
                        restaurant.getCuisine(),
                        restaurant.getOpeningHours()
                ))
                .collect(Collectors.toList());

        return ResponseEntity.ok(restaurantDtos);
    }
}