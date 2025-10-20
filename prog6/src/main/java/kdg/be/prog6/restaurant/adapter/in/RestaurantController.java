package kdg.be.prog6.restaurant.adapter.in;

import kdg.be.prog6.restaurant.adapter.in.response.RestaurantDto;
import kdg.be.prog6.restaurant.adapter.in.request.OpenRestaurantRequest;
import kdg.be.prog6.restaurant.adapter.in.request.UpdateDishRequest;
import kdg.be.prog6.restaurant.adapter.in.request.UpdateDishRequest;
import kdg.be.prog6.restaurant.adapter.in.request.UpdateDishRequest;
import kdg.be.prog6.restaurant.core.FindAllRestaurantsUseCaseImpl;
import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;
import kdg.be.prog6.restaurant.domain.exceptions.DishNameNotUniqueException;
import kdg.be.prog6.restaurant.domain.exceptions.TooManyPublishedDishesException;
import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;
import kdg.be.prog6.restaurant.domain.exceptions.DishNameNotUniqueException;
import kdg.be.prog6.restaurant.domain.exceptions.TooManyPublishedDishesException;
import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;
import kdg.be.prog6.restaurant.port.in.UpdateDraftDishUseCase;
import kdg.be.prog6.restaurant.port.in.PublishDishUseCase;
import kdg.be.prog6.restaurant.port.in.UpdateDraftDishCommand;
import kdg.be.prog6.restaurant.port.in.PublishDishCommand;
import kdg.be.prog6.restaurant.domain.exceptions.DishNameNotUniqueException;
import org.springframework.http.HttpStatus;
import kdg.be.prog6.restaurant.domain.exceptions.TooManyPublishedDishesException;
import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.port.in.UpdateDraftDishUseCase;
import kdg.be.prog6.restaurant.port.in.PublishDishUseCase;
import kdg.be.prog6.restaurant.port.in.UpdateDraftDishCommand;
import kdg.be.prog6.restaurant.port.in.PublishDishCommand;
import kdg.be.prog6.restaurant.domain.TimeRange;
import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;
import kdg.be.prog6.restaurant.domain.exceptions.DishNameNotUniqueException;
import java.util.UUID;
import kdg.be.prog6.restaurant.port.in.UpdateDraftDishUseCase;
import kdg.be.prog6.restaurant.port.in.PublishDishUseCase;
import kdg.be.prog6.restaurant.port.in.UpdateDraftDishCommand;
import kdg.be.prog6.restaurant.port.in.PublishDishCommand;
import kdg.be.prog6.restaurant.domain.exceptions.TooManyPublishedDishesException;
import org.springframework.http.HttpStatus;
import kdg.be.prog6.restaurant.domain.exceptions.OwnerNotFoundException;
import kdg.be.prog6.restaurant.port.in.FindAllRestaurantsPort;
    private final UpdateDraftDishUseCase updateDraftDishUseCase;
    private final PublishDishUseCase publishDishUseCase;
import kdg.be.prog6.restaurant.port.in.FindRestaurantsByTimeQuery;
    public RestaurantController(
            OpenRestaurantUseCase openRestaurantUseCase,
            FindAllRestaurantsPort findAllRestaurantsPort,
            FindRestaurantsByTimeQuery findRestaurantsByTimeQuery,
            UpdateDraftDishUseCase updateDraftDishUseCase,
            PublishDishUseCase publishDishUseCase
    ) {
import kdg.be.prog6.restaurant.port.in.UpdateDraftDishUseCase;
import kdg.be.prog6.restaurant.port.in.PublishDishUseCase;
import kdg.be.prog6.restaurant.port.in.UpdateDraftDishCommand;
        this.updateDraftDishUseCase = updateDraftDishUseCase;
        this.publishDishUseCase = publishDishUseCase;
import kdg.be.prog6.restaurant.port.in.PublishDishCommand;
import kdg.be.prog6.restaurant.port.in.OpenRestaurantUseCase;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import kdg.be.prog6.restaurant.port.in.UpdateDraftDishUseCase;
import kdg.be.prog6.restaurant.port.in.PublishDishUseCase;
import kdg.be.prog6.restaurant.port.in.UpdateDraftDishCommand;
import kdg.be.prog6.restaurant.port.in.PublishDishCommand;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
    private final UpdateDraftDishUseCase updateDraftDishUseCase;
    private final PublishDishUseCase publishDishUseCase;

    public RestaurantController(
            OpenRestaurantUseCase openRestaurantUseCase,
            FindAllRestaurantsPort findAllRestaurantsPort,
            FindRestaurantsByTimeQuery findRestaurantsByTimeQuery,
            UpdateDraftDishUseCase updateDraftDishUseCase,
            PublishDishUseCase publishDishUseCase
    ) {
import java.util.UUID;
import java.time.Duration;
import java.time.LocalTime;
        this.updateDraftDishUseCase = updateDraftDishUseCase;
        this.publishDishUseCase = publishDishUseCase;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

    private final UpdateDraftDishUseCase updateDraftDishUseCase;
    private final PublishDishUseCase publishDishUseCase;
@RestController
    public RestaurantController(
            OpenRestaurantUseCase openRestaurantUseCase,
            FindAllRestaurantsPort findAllRestaurantsPort,
            FindRestaurantsByTimeQuery findRestaurantsByTimeQuery,
            UpdateDraftDishUseCase updateDraftDishUseCase,
            PublishDishUseCase publishDishUseCase
    ) {

    private final OpenRestaurantUseCase openRestaurantUseCase;
    private final FindAllRestaurantsPort findAllRestaurantsPort;
        this.updateDraftDishUseCase = updateDraftDishUseCase;
        this.publishDishUseCase = publishDishUseCase;
    private final FindRestaurantsByTimeQuery findRestaurantsByTimeQuery;
    private final UpdateDraftDishUseCase updateDraftDishUseCase;
    private final PublishDishUseCase publishDishUseCase;

    public RestaurantController(
            OpenRestaurantUseCase openRestaurantUseCase,
            FindAllRestaurantsPort findAllRestaurantsPort,
            FindRestaurantsByTimeQuery findRestaurantsByTimeQuery,
            UpdateDraftDishUseCase updateDraftDishUseCase,
            PublishDishUseCase publishDishUseCase
    ) {
        this.openRestaurantUseCase = openRestaurantUseCase;
        this.findAllRestaurantsPort = findAllRestaurantsPort;
        this.findRestaurantsByTimeQuery = findRestaurantsByTimeQuery;
        this.updateDraftDishUseCase = updateDraftDishUseCase;
        this.publishDishUseCase = publishDishUseCase;
    }

    @PostMapping("/restaurants")
    public ResponseEntity<RestaurantDto> openRestaurant(@RequestBody OpenRestaurantRequest request) throws OwnerNotFoundException {
        // Parse opening hours from request Map<String,String> to Map<DayOfWeek, TimeRange>
        Map<DayOfWeek, TimeRange> openingHours = null;
        try {
            Map<String, String> raw = request.openingHours();
            if (raw != null) {
                openingHours = raw.entrySet().stream()
                        .collect(Collectors.toMap(
                                e -> DayOfWeek.valueOf(e.getKey().toUpperCase()),
                                e -> {
                                    String val = e.getValue();
                                    String[] parts = val.split("-");
                                    LocalTime open = LocalTime.parse(parts[0].trim());
                                    LocalTime close = LocalTime.parse(parts[1].trim());
                                    return new TimeRange(open, close);
                                }
                        ));
            }
        } catch (IllegalArgumentException | DateTimeParseException | ArrayIndexOutOfBoundsException ex) {
            return ResponseEntity.badRequest().build();

    @PutMapping("/restaurants/{restaurantId}/dishes/{dishId}")
    public ResponseEntity<RestaurantDto> updateDraftDish(
            @PathVariable UUID restaurantId,
            @PathVariable UUID dishId,
            @RequestBody UpdateDishRequest request
    ) {
        UpdateDraftDishCommand cmd = new UpdateDraftDishCommand(
                restaurantId,
                dishId,
                request.name(),
                request.type(),
                request.foodTag(),
                request.description(),
                request.price(),
                request.picture()
        );

        try {
            Restaurant updated = this.updateDraftDishUseCase.updateDraftDish(cmd);
            return ResponseEntity.ok(new RestaurantDto(
                    updated.getRestaurantId().uuid(),
                    updated.getName(),
                    updated.getAddress(),
                    updated.getUrl(),
                    updated.getDefaultPreparationTime(),
                    updated.getCuisine(),
                    updated.getOpeningHours()
            ));
        } catch (RestaurantNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (DishNameNotUniqueException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PostMapping("/restaurants/{restaurantId}/dishes/{dishId}/publish")
    public ResponseEntity<RestaurantDto> publishDish(
            @PathVariable UUID restaurantId,
            @PathVariable UUID dishId
    ) {
        PublishDishCommand cmd = new PublishDishCommand(restaurantId, dishId);
        try {
            Restaurant updated = this.publishDishUseCase.publishDish(cmd);
            return ResponseEntity.ok(new RestaurantDto(
                    updated.getRestaurantId().uuid(),
                    updated.getName(),
                    updated.getAddress(),
                    updated.getUrl(),
                    updated.getDefaultPreparationTime(),
                    updated.getCuisine(),
                    updated.getOpeningHours()
            ));
        } catch (RestaurantNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (TooManyPublishedDishesException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

        }

        OpenRestaurantCommand command = new OpenRestaurantCommand(
                request.ownerId(),
                request.name(),
                request.fullAddress(),
                request.contactEmail(),
                request.pictureUrls(),
                Duration.ofMinutes(request.defaultPreparationTimeInMinutes()),
                request.cuisine(),
                openingHours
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

    @PutMapping("/restaurants/{restaurantId}/dishes/{dishId}")
    public ResponseEntity<RestaurantDto> updateDraftDish(
            @PathVariable UUID restaurantId,
            @PathVariable UUID dishId,
            @RequestBody UpdateDishRequest request
    ) {
        UpdateDraftDishCommand cmd = new UpdateDraftDishCommand(
                restaurantId,
                dishId,
                request.name(),
                request.type(),
                request.foodTag(),
                request.description(),
                request.price(),
                request.picture()
        );

        try {
            Restaurant updated = this.updateDraftDishUseCase.updateDraftDish(cmd);
            return ResponseEntity.ok(new RestaurantDto(
                    updated.getRestaurantId().uuid(),
                    updated.getName(),
                    updated.getAddress(),
                    updated.getUrl(),
                    updated.getDefaultPreparationTime(),
                    updated.getCuisine(),
                    updated.getOpeningHours()
            ));
        } catch (Exception e) {
            if (e instanceof RestaurantNotFoundException) return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            if (e instanceof DishNameNotUniqueException) return ResponseEntity.status(HttpStatus.CONFLICT).build();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PostMapping("/restaurants/{restaurantId}/dishes/{dishId}/publish")
    public ResponseEntity<RestaurantDto> publishDish(
            @PathVariable UUID restaurantId,
            @PathVariable UUID dishId
    ) {
        PublishDishCommand cmd = new PublishDishCommand(restaurantId, dishId);
        try {
            Restaurant updated = this.publishDishUseCase.publishDish(cmd);
            return ResponseEntity.ok(new RestaurantDto(
                    updated.getRestaurantId().uuid(),
                    updated.getName(),
                    updated.getAddress(),
                    updated.getUrl(),
                    updated.getDefaultPreparationTime(),
                    updated.getCuisine(),
                    updated.getOpeningHours()
            ));
        } catch (Exception e) {
            if (e instanceof RestaurantNotFoundException) return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            if (e instanceof TooManyPublishedDishesException) return ResponseEntity.status(HttpStatus.CONFLICT).build();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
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
    @GetMapping("/restaurants/open-at")
    public ResponseEntity<List<RestaurantDto>> findOpenRestaurants(
            @RequestParam DayOfWeek day,
            @RequestParam @DateTimeFormat(pattern = "HH:mm") LocalTime time

    @PutMapping("/restaurants/{restaurantId}/dishes/{dishId}")
    public ResponseEntity<RestaurantDto> updateDraftDish(
            @PathVariable UUID restaurantId,
            @PathVariable UUID dishId,
            @RequestBody UpdateDishRequest request
    ) {
        UpdateDraftDishCommand cmd = new UpdateDraftDishCommand(
                restaurantId,
                dishId,
                request.name(),
                request.type(),
                request.foodTag(),
                request.description(),
                request.price(),
                request.picture()
        );

        try {
            Restaurant updated = this.updateDraftDishUseCase.updateDraftDish(cmd);
            return ResponseEntity.ok(new RestaurantDto(
                    updated.getRestaurantId().uuid(),
                    updated.getName(),
                    updated.getAddress(),
                    updated.getUrl(),
                    updated.getDefaultPreparationTime(),
                    updated.getCuisine(),
                    updated.getOpeningHours()
            ));
        } catch (RestaurantNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (DishNameNotUniqueException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(null);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PostMapping("/restaurants/{restaurantId}/dishes/{dishId}/publish")
    public ResponseEntity<RestaurantDto> publishDish(
            @PathVariable UUID restaurantId,
            @PathVariable UUID dishId
    ) {
        PublishDishCommand cmd = new PublishDishCommand(restaurantId, dishId);
        try {
            Restaurant updated = this.publishDishUseCase.publishDish(cmd);
            return ResponseEntity.ok(new RestaurantDto(
                    updated.getRestaurantId().uuid(),
                    updated.getName(),
                    updated.getAddress(),
                    updated.getUrl(),
                    updated.getDefaultPreparationTime(),
                    updated.getCuisine(),
                    updated.getOpeningHours()
            ));
        } catch (RestaurantNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (TooManyPublishedDishesException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    ) {
        List<Restaurant> restaurants = findRestaurantsByTimeQuery.findOpenRestaurants(day, time);

        List<RestaurantDto> restaurantDtos = restaurants.stream()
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

    @PutMapping("/restaurants/{restaurantId}/dishes/{dishId}")
    public ResponseEntity<RestaurantDto> updateDraftDish(
            @PathVariable UUID restaurantId,
            @PathVariable UUID dishId,
            @RequestBody UpdateDishRequest request
    ) {
        UpdateDraftDishCommand cmd = new UpdateDraftDishCommand(
                restaurantId,
                dishId,
                request.name(),
                request.type(),
                request.foodTag(),
                request.description(),
                request.price(),
                request.picture()
        );

        Restaurant updated = this.updateDraftDishUseCase.updateDraftDish(cmd);

        return ResponseEntity.ok(new RestaurantDto(
                updated.getRestaurantId().uuid(),
                updated.getName(),
                updated.getAddress(),
                updated.getUrl(),
                updated.getDefaultPreparationTime(),
                updated.getCuisine(),
                updated.getOpeningHours()
        ));
    }

    @PostMapping("/restaurants/{restaurantId}/dishes/{dishId}/publish")
    public ResponseEntity<RestaurantDto> publishDish(
            @PathVariable UUID restaurantId,
            @PathVariable UUID dishId
    ) {
        PublishDishCommand cmd = new PublishDishCommand(restaurantId, dishId);
        Restaurant updated = this.publishDishUseCase.publishDish(cmd);

        return ResponseEntity.ok(new RestaurantDto(
                updated.getRestaurantId().uuid(),
                updated.getName(),
                updated.getAddress(),
                updated.getUrl(),
                updated.getDefaultPreparationTime(),
                updated.getCuisine(),
                updated.getOpeningHours()
        ));
    }
}