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
import kdg.be.prog6.restaurant.port.in.UnpublishDishUseCase;
import kdg.be.prog6.restaurant.port.in.UnpublishDishCommand;
import kdg.be.prog6.restaurant.port.in.MarkDishOutOfStockUseCase;
import kdg.be.prog6.restaurant.port.in.MarkDishOutOfStockCommand;
import kdg.be.prog6.restaurant.port.in.RestockDishUseCase;
import kdg.be.prog6.restaurant.port.in.RestockDishCommand;
import kdg.be.prog6.restaurant.port.in.SetRestaurantOpenUseCase;
import kdg.be.prog6.restaurant.port.in.SetRestaurantOpenCommand;
import kdg.be.prog6.restaurant.adapter.in.request.SetRestaurantOpenRequest;
import kdg.be.prog6.restaurant.port.in.ApplyAllPendingDishChangesUseCase;
import kdg.be.prog6.restaurant.port.in.ApplyAllPendingDishChangesCommand;
import kdg.be.prog6.restaurant.port.in.ScheduleDishChangesUseCase;
import kdg.be.prog6.restaurant.adapter.in.request.ScheduleDishChangesRequest;
import kdg.be.prog6.restaurant.adapter.in.response.ScheduleDishChangesResponse;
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
    private final SetRestaurantOpenUseCase setRestaurantOpenUseCase;
    private final ApplyAllPendingDishChangesUseCase applyAllPendingDishChangesUseCase;

    private final AddDishToDraftsUseCase addDishToDraftsUseCase;
    private final UpdateDraftDishUseCase updateDraftDishUseCase;
    private final PublishDishUseCase publishDishUseCase;
    private final UnpublishDishUseCase unpublishDishUseCase;
    private final MarkDishOutOfStockUseCase markOutOfStockUseCase;
    private final RestockDishUseCase restockDishUseCase;
    private final ScheduleDishChangesUseCase scheduleDishChangesUseCase;

    public RestaurantController(OpenRestaurantUseCase openRestaurantUseCase,
                                FindAllRestaurantsPort findAllRestaurantsPort,
                                SetRestaurantOpenUseCase setRestaurantOpenUseCase,
                                ApplyAllPendingDishChangesUseCase applyAllPendingDishChangesUseCase,
                                AddDishToDraftsUseCase addDishToDraftsUseCase,
                                UpdateDraftDishUseCase updateDraftDishUseCase,
                                PublishDishUseCase publishDishUseCase,
                                UnpublishDishUseCase unpublishDishUseCase,
                                MarkDishOutOfStockUseCase markOutOfStockUseCase,
                                RestockDishUseCase restockDishUseCase,
                                ScheduleDishChangesUseCase scheduleDishChangesUseCase) {
        this.openRestaurantUseCase = openRestaurantUseCase;
        this.findAllRestaurantsPort = findAllRestaurantsPort;
        this.setRestaurantOpenUseCase = setRestaurantOpenUseCase;
        this.applyAllPendingDishChangesUseCase = applyAllPendingDishChangesUseCase;
        this.addDishToDraftsUseCase = addDishToDraftsUseCase;
        this.updateDraftDishUseCase = updateDraftDishUseCase;
        this.publishDishUseCase = publishDishUseCase;
        this.unpublishDishUseCase = unpublishDishUseCase;
        this.markOutOfStockUseCase = markOutOfStockUseCase;
        this.restockDishUseCase = restockDishUseCase;
        this.scheduleDishChangesUseCase = scheduleDishChangesUseCase;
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
                    restaurant.getOpeningHours(),
                    restaurant.isOpen()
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
                        restaurant.getOpeningHours(),
                        restaurant.isOpen()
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
                    restaurant.getOpeningHours(),
                    restaurant.isOpen()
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
                    restaurant.getOpeningHours(),
                    restaurant.isOpen()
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
                    restaurant.getOpeningHours(),
                    restaurant.isOpen()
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

    @PostMapping("/restaurants/{restaurantId}/dishes/{dishId}/unpublish")
    public ResponseEntity<RestaurantDto> unpublishDish(@PathVariable UUID restaurantId, @PathVariable UUID dishId) {
        UnpublishDishCommand cmd = new UnpublishDishCommand(restaurantId, dishId);
        try {
            Restaurant restaurant = unpublishDishUseCase.unpublishDish(cmd);
            return ResponseEntity.ok(new RestaurantDto(
                    restaurant.getRestaurantId().uuid(),
                    restaurant.getName(),
                    restaurant.getAddress(),
                    restaurant.getUrl(),
                    restaurant.getDefaultPreparationTime(),
                    restaurant.getCuisine(),
                    restaurant.getOpeningHours(),
                    restaurant.isOpen()
            ));
        } catch (RestaurantNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(400).build();
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @PostMapping("/restaurants/{restaurantId}/dishes/{dishId}/out-of-stock")
    public ResponseEntity<RestaurantDto> markOutOfStock(@PathVariable UUID restaurantId, @PathVariable UUID dishId) {
        MarkDishOutOfStockCommand cmd = new MarkDishOutOfStockCommand(restaurantId, dishId);
        try {
            Restaurant restaurant = markOutOfStockUseCase.markOutOfStock(cmd);
            return ResponseEntity.ok(new RestaurantDto(
                    restaurant.getRestaurantId().uuid(),
                    restaurant.getName(),
                    restaurant.getAddress(),
                    restaurant.getUrl(),
                    restaurant.getDefaultPreparationTime(),
                    restaurant.getCuisine(),
                    restaurant.getOpeningHours(),
                    restaurant.isOpen()
            ));
        } catch (RestaurantNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(400).build();
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @PostMapping("/restaurants/{restaurantId}/dishes/{dishId}/restock")
    public ResponseEntity<RestaurantDto> restockDish(@PathVariable UUID restaurantId, @PathVariable UUID dishId) {
        RestockDishCommand cmd = new RestockDishCommand(restaurantId, dishId);
        try {
            Restaurant restaurant = restockDishUseCase.restockDish(cmd);
            return ResponseEntity.ok(new RestaurantDto(
                    restaurant.getRestaurantId().uuid(),
                    restaurant.getName(),
                    restaurant.getAddress(),
                    restaurant.getUrl(),
                    restaurant.getDefaultPreparationTime(),
                    restaurant.getCuisine(),
                    restaurant.getOpeningHours(),
                    restaurant.isOpen()
            ));
        } catch (RestaurantNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(400).build();
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @PostMapping("/restaurants/{restaurantId}/open")
    public ResponseEntity<RestaurantDto> setRestaurantOpen(@PathVariable UUID restaurantId, @RequestBody SetRestaurantOpenRequest request) {
        SetRestaurantOpenCommand cmd = new SetRestaurantOpenCommand(restaurantId, request.open());
        try {
            Restaurant restaurant = setRestaurantOpenUseCase.setRestaurantOpen(cmd);
            return ResponseEntity.ok(new RestaurantDto(
                    restaurant.getRestaurantId().uuid(),
                    restaurant.getName(),
                    restaurant.getAddress(),
                    restaurant.getUrl(),
                    restaurant.getDefaultPreparationTime(),
                    restaurant.getCuisine(),
                    restaurant.getOpeningHours(),
                    restaurant.isOpen()
            ));
        } catch (RestaurantNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @PostMapping("/restaurants/{restaurantId}/dishes/apply-pending")
    public ResponseEntity<RestaurantDto> applyAllPendingDishChanges(@PathVariable UUID restaurantId) {
        ApplyAllPendingDishChangesCommand cmd = new ApplyAllPendingDishChangesCommand(restaurantId);
        try {
            Restaurant restaurant = applyAllPendingDishChangesUseCase.applyAllPendingDishChanges(cmd);
            return ResponseEntity.ok(new RestaurantDto(
                    restaurant.getRestaurantId().uuid(),
                    restaurant.getName(),
                    restaurant.getAddress(),
                    restaurant.getUrl(),
                    restaurant.getDefaultPreparationTime(),
                    restaurant.getCuisine(),
                    restaurant.getOpeningHours(),
                    restaurant.isOpen()
            ));
        } catch (RestaurantNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (TooManyPublishedDishesException e) {
            return ResponseEntity.status(409).build();
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @PostMapping("/restaurants/{restaurantId}/dishes/schedule-changes")
    public ResponseEntity<ScheduleDishChangesResponse> scheduleDishChanges(@PathVariable UUID restaurantId, @RequestBody ScheduleDishChangesRequest request) {
        try {
            var changes = request.changes().stream()
                    .map(i -> new ScheduleDishChangesUseCase.ChangeItem(i.dishId(), switch (i.action()) {
                        case PUBLISH -> ScheduleDishChangesUseCase.Action.PUBLISH;
                        case UNPUBLISH -> ScheduleDishChangesUseCase.Action.UNPUBLISH;
                    }))
                    .toList();
            var cmd = new ScheduleDishChangesUseCase.ScheduleDishChangesCommand(
                    restaurantId,
                    request.scheduledAt(),
                    changes
            );
            UUID batchId = scheduleDishChangesUseCase.schedule(cmd);
            return ResponseEntity.accepted().body(new ScheduleDishChangesResponse(batchId));
        } catch (RestaurantNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

}

