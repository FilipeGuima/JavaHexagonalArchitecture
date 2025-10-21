package kdg.be.prog6.restaurant.adapter.in;

import kdg.be.prog6.restaurant.adapter.in.response.RestaurantDto;
import kdg.be.prog6.restaurant.adapter.in.request.OpenRestaurantRequest;
import kdg.be.prog6.restaurant.adapter.in.request.UpdateDishRequest;
import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.domain.TimeRange;
import kdg.be.prog6.restaurant.domain.exceptions.OwnerNotFoundException;
import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;
import kdg.be.prog6.restaurant.domain.exceptions.DishNameNotUniqueException;
import kdg.be.prog6.restaurant.domain.exceptions.TooManyPublishedDishesException;
import kdg.be.prog6.restaurant.port.in.FindAllRestaurantsPort;
import kdg.be.prog6.restaurant.port.in.OpenRestaurantCommand;
import kdg.be.prog6.restaurant.port.in.OpenRestaurantUseCase;
import kdg.be.prog6.restaurant.port.in.AddDishToDraftsUseCase;
import kdg.be.prog6.restaurant.port.in.AddDishToDraftsCommand;
import kdg.be.prog6.restaurant.port.in.UpdateDraftDishUseCase;
import kdg.be.prog6.restaurant.port.in.UpdateDraftDishCommand;
import kdg.be.prog6.restaurant.port.in.PublishDishUseCase;
import kdg.be.prog6.restaurant.port.in.PublishDishCommand;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.time.DayOfWeek;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
public class RestaurantController {

    private final OpenRestaurantUseCase openRestaurantUseCase;
    private final FindAllRestaurantsPort findAllRestaurantsPort;

    private final AddDishToDraftsUseCase addDishToDraftsUseCase;
    private final UpdateDraftDishUseCase updateDraftDishUseCase;
    private final PublishDishUseCase publishDishUseCase;

    public RestaurantController(OpenRestaurantUseCase openRestaurantUseCase,
                                FindAllRestaurantsPort findAllRestaurantsPort,
                                AddDishToDraftsUseCase addDishToDraftsUseCase,
                                UpdateDraftDishUseCase updateDraftDishUseCase,
                                PublishDishUseCase publishDishUseCase) {
        this.openRestaurantUseCase = openRestaurantUseCase;
        this.findAllRestaurantsPort = findAllRestaurantsPort;
        this.addDishToDraftsUseCase = addDishToDraftsUseCase;
        this.updateDraftDishUseCase = updateDraftDishUseCase;
        this.publishDishUseCase = publishDishUseCase;
    }

    @PostMapping("/restaurants")
    public ResponseEntity<RestaurantDto> openRestaurant(@RequestBody OpenRestaurantRequest request) {
        Map<DayOfWeek, TimeRange> parsedOpeningHours = request.openingHours();
        if (parsedOpeningHours == null) parsedOpeningHours = Map.of();

        OpenRestaurantCommand command = new OpenRestaurantCommand(
                request.ownerId(),
                request.name(),
                request.fullAddress(),
                request.contactEmail(),
                request.pictureUrls(),
                Duration.ofMinutes(request.defaultPreparationTimeInMinutes()),
                request.cuisine(),
                parsedOpeningHours
        );

        try {
            Restaurant restaurant = this.openRestaurantUseCase.openRestaurant(command);

            return ResponseEntity.ok(new RestaurantDto(
                    restaurant.getRestaurantId().uuid(),
                    restaurant.getName(),
                    restaurant.getAddress(),
                    restaurant.getUrl(),
                    restaurant.getDefaultPreparationTime(),
                    restaurant.getCuisine(),
                    restaurant.getOpeningHours()
            ));
        } catch (OwnerNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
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

    @PostMapping("/restaurants/{restaurantId}/dishes")
    public ResponseEntity<RestaurantDto> addDishToDrafts(@PathVariable UUID restaurantId, @RequestBody UpdateDishRequest request) {
        AddDishToDraftsCommand cmd = new AddDishToDraftsCommand(
                restaurantId,
                request.name(),
                request.type(),
                request.foodTags(),
                request.description(),
                request.price(),
                request.picture()
        );

        try {
            Restaurant restaurant = addDishToDraftsUseCase.addDishToDrafts(cmd);
            return ResponseEntity.ok(new RestaurantDto(
                    restaurant.getRestaurantId().uuid(),
                    restaurant.getName(),
                    restaurant.getAddress(),
                    restaurant.getUrl(),
                    restaurant.getDefaultPreparationTime(),
                    restaurant.getCuisine(),
                    restaurant.getOpeningHours()
            ));
        } catch (RestaurantNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (DishNameNotUniqueException e) {
            return ResponseEntity.status(409).build();
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @PutMapping("/restaurants/{restaurantId}/dishes/{dishId}")
    public ResponseEntity<RestaurantDto> updateDraftDish(@PathVariable UUID restaurantId, @PathVariable UUID dishId, @RequestBody UpdateDishRequest request) {
        UpdateDraftDishCommand cmd = new UpdateDraftDishCommand(
                restaurantId,
                dishId,
                request.name(),
                request.type(),
                request.foodTags(),
                request.description(),
                request.price(),
                request.picture()
        );

        try {
            Restaurant restaurant = updateDraftDishUseCase.updateDraftDish(cmd);
            return ResponseEntity.ok(new RestaurantDto(
                    restaurant.getRestaurantId().uuid(),
                    restaurant.getName(),
                    restaurant.getAddress(),
                    restaurant.getUrl(),
                    restaurant.getDefaultPreparationTime(),
                    restaurant.getCuisine(),
                    restaurant.getOpeningHours()
            ));
        } catch (RestaurantNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (DishNameNotUniqueException e) {
            return ResponseEntity.status(409).build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(400).build();
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @PostMapping("/restaurants/{restaurantId}/dishes/{dishId}/publish")
    public ResponseEntity<RestaurantDto> publishDish(@PathVariable UUID restaurantId, @PathVariable UUID dishId) {
        PublishDishCommand cmd = new PublishDishCommand(restaurantId, dishId);
        try {
            Restaurant restaurant = publishDishUseCase.publishDish(cmd);
            return ResponseEntity.ok(new RestaurantDto(
                    restaurant.getRestaurantId().uuid(),
                    restaurant.getName(),
                    restaurant.getAddress(),
                    restaurant.getUrl(),
                    restaurant.getDefaultPreparationTime(),
                    restaurant.getCuisine(),
                    restaurant.getOpeningHours()
            ));
        } catch (RestaurantNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (TooManyPublishedDishesException e) {
            return ResponseEntity.status(409).build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(400).build();
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

}