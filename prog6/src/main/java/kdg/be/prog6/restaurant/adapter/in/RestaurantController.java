package kdg.be.prog6.restaurant.adapter.in;

import kdg.be.prog6.restaurant.domain.TimeRange;
import kdg.be.prog6.restaurant.adapter.in.request.OpenRestaurantRequest;
import kdg.be.prog6.restaurant.adapter.in.request.UpdateDishRequest;
import kdg.be.prog6.restaurant.adapter.in.response.DishDto;
import kdg.be.prog6.restaurant.adapter.in.response.RestaurantDto;
import kdg.be.prog6.restaurant.adapter.in.response.OwnerRestaurantDto;
import kdg.be.prog6.restaurant.domain.exceptions.RestaurantNotFoundException;
import kdg.be.prog6.restaurant.domain.exceptions.DishNameNotUniqueException;
import kdg.be.prog6.restaurant.domain.exceptions.TooManyPublishedDishesException;
import kdg.be.prog6.restaurant.domain.exceptions.InvalidDishStatusTransitionException;
import kdg.be.prog6.restaurant.domain.exceptions.DishNotFoundException;
import kdg.be.prog6.restaurant.domain.exceptions.OwnerAlreadyHasRestaurantException;
import kdg.be.prog6.restaurant.port.in.*;
import kdg.be.prog6.restaurant.adapter.in.request.SetRestaurantOpenRequest;
import kdg.be.prog6.restaurant.adapter.in.request.ScheduleDishChangesRequest;
import kdg.be.prog6.restaurant.adapter.in.response.ScheduleDishChangesResponse;
import kdg.be.prog6.restaurant.domain.exceptions.InvalidScheduleDishChangesRequestException;
import kdg.be.prog6.restaurant.domain.Cuisine;
import kdg.be.prog6.restaurant.domain.Type;
import kdg.be.prog6.restaurant.domain.FoodTag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

import kdg.be.prog6.common.Address;
import kdg.be.prog6.restaurant.port.in.FindOwnerRestaurantByOwnerIdQuery;
import kdg.be.prog6.restaurant.port.in.GetCuisinesQuery;
import kdg.be.prog6.restaurant.port.in.GetFoodTagsQuery;

@RestController
public class RestaurantController {

    private final OpenRestaurantUseCase openRestaurantUseCase;
    private final FindAllRestaurantsQuery findAllRestaurantsQuery;
    private final SetRestaurantOpenUseCase setRestaurantOpenUseCase;
    private final ApplyAllPendingDishChangesUseCase applyAllPendingDishChangesUseCase;

    private final AddDishToDraftsUseCase addDishToDraftsUseCase;
    private final UpdateDraftDishUseCase updateDraftDishUseCase;
    private final PublishDishUseCase publishDishUseCase;
    private final UnpublishDishUseCase unpublishDishUseCase;
    private final MarkDishOutOfStockUseCase markOutOfStockUseCase;
    private final RestockDishUseCase restockDishUseCase;
    private final ScheduleDishChangesUseCase scheduleDishChangesUseCase;
    private final FindRestaurantsQuery findRestaurantsQuery;
    private final FindRestaurantByIdQuery findRestaurantByIdQuery;
    private final FindMenuQuery findMenuQuery;
    private final GetPriceEvolutionQuery getPriceEvolutionQuery;
    private final FindOwnerRestaurantByOwnerIdQuery findOwnerRestaurantByOwnerIdQuery;
    private final GetCuisinesQuery getCuisinesQuery;
    private final GetFoodTagsQuery getFoodTagsQuery;

    public RestaurantController(OpenRestaurantUseCase openRestaurantUseCase,
                                FindAllRestaurantsQuery findAllRestaurantsQuery,
                                SetRestaurantOpenUseCase setRestaurantOpenUseCase,
                                ApplyAllPendingDishChangesUseCase applyAllPendingDishChangesUseCase,
                                AddDishToDraftsUseCase addDishToDraftsUseCase,
                                UpdateDraftDishUseCase updateDraftDishUseCase,
                                PublishDishUseCase publishDishUseCase,
                                UnpublishDishUseCase unpublishDishUseCase,
                                MarkDishOutOfStockUseCase markOutOfStockUseCase,
                                RestockDishUseCase restockDishUseCase,
                                ScheduleDishChangesUseCase scheduleDishChangesUseCase,
                                FindRestaurantsQuery findRestaurantsQuery,
                                FindRestaurantByIdQuery findRestaurantByIdQuery,
                                FindMenuQuery findMenuQuery,
                                GetPriceEvolutionQuery getPriceEvolutionQuery,
                                FindOwnerRestaurantByOwnerIdQuery findOwnerRestaurantByOwnerIdQuery,
                                GetCuisinesQuery getCuisinesQuery,
                                GetFoodTagsQuery getFoodTagsQuery) {
        this.openRestaurantUseCase = openRestaurantUseCase;
        this.findAllRestaurantsQuery = findAllRestaurantsQuery;
        this.setRestaurantOpenUseCase = setRestaurantOpenUseCase;
        this.applyAllPendingDishChangesUseCase = applyAllPendingDishChangesUseCase;
        this.addDishToDraftsUseCase = addDishToDraftsUseCase;
        this.updateDraftDishUseCase = updateDraftDishUseCase;
        this.publishDishUseCase = publishDishUseCase;
        this.unpublishDishUseCase = unpublishDishUseCase;
        this.markOutOfStockUseCase = markOutOfStockUseCase;
        this.restockDishUseCase = restockDishUseCase;
        this.scheduleDishChangesUseCase = scheduleDishChangesUseCase;
        this.findRestaurantsQuery = findRestaurantsQuery;
        this.findRestaurantByIdQuery = findRestaurantByIdQuery;
        this.findMenuQuery = findMenuQuery;
        this.getPriceEvolutionQuery = getPriceEvolutionQuery;
        this.findOwnerRestaurantByOwnerIdQuery = findOwnerRestaurantByOwnerIdQuery;
        this.getCuisinesQuery = getCuisinesQuery;
        this.getFoodTagsQuery = getFoodTagsQuery;
    }

    private Cuisine parseCuisine(String cuisine) {
        if (cuisine == null) return null;
        return Cuisine.valueOf(cuisine.trim().toUpperCase());
    }

    private Map<DayOfWeek, TimeRange> parseOpeningHours(Map<String, kdg.be.prog6.restaurant.adapter.in.request.TimeRangeDto> openingHours) {
        if (openingHours == null || openingHours.isEmpty()) return Map.of();
        return openingHours.entrySet().stream().collect(Collectors.toMap(
                e -> DayOfWeek.valueOf(e.getKey().trim().toUpperCase()),
                e -> {
                    var dto = e.getValue();
                    var open = LocalTime.parse(dto.open());
                    var close = LocalTime.parse(dto.close());
                    return new TimeRange(open, close);
                }
        ));
    }

    private Type parseType(String type) {
        if (type == null) return null;
        return Type.valueOf(type.trim().toUpperCase());
    }

    private List<FoodTag> parseFoodTags(List<String> tags) {
        if (tags == null) return List.of();
        return tags.stream().map(t -> FoodTag.valueOf(t.trim().toUpperCase())).toList();
    }

    @PreAuthorize("hasAuthority('owner')")
    @PostMapping("/restaurants")
    public ResponseEntity<OwnerRestaurantDto> openRestaurant(@AuthenticationPrincipal Jwt jwt, @RequestBody OpenRestaurantRequest request) {
        Map<DayOfWeek, TimeRange> parsedOpeningHours;
        Cuisine cuisine;
        try {
            parsedOpeningHours = parseOpeningHours(request.openingHours());
            cuisine = parseCuisine(request.cuisine());
        } catch (Exception ex) {
            return ResponseEntity.badRequest().build();
        }

        UUID ownerIdFromToken = UUID.fromString(jwt.getSubject());
        Address address = new Address(
                request.street(),
                request.houseNumber(),
                request.postalCode(),
                request.city(),
                request.country()
        );
        OpenRestaurantCommand command = new OpenRestaurantCommand(
                ownerIdFromToken,
                request.name(),
                address,
                request.contactEmail(),
                request.pictureUrls(),
                Duration.ofMinutes(request.defaultPreparationTimeInMinutes()),
                cuisine,
                parsedOpeningHours
        );

        try {
            OwnerRestaurantDto restaurant = this.openRestaurantUseCase.openRestaurant(command);
            return ResponseEntity.ok(restaurant);
        } catch (OwnerAlreadyHasRestaurantException e) {
            return ResponseEntity.status(409).build();
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("/restaurants")
    public ResponseEntity<List<RestaurantDto>> findAll() {
        List<RestaurantDto> restaurantDtos = this.findAllRestaurantsQuery.findAll();
        return ResponseEntity.ok(restaurantDtos);
    }

    @PreAuthorize("hasAuthority('owner') and @restaurantOwnershipSecurity.isOwner(authentication.name, #restaurantId)")
    @PostMapping("/restaurants/{restaurantId}/dishes")
    public ResponseEntity<OwnerRestaurantDto> addDishToDrafts(@PathVariable UUID restaurantId, @RequestBody UpdateDishRequest request) {
        Type type;
        List<FoodTag> tags;
        try {
            type = parseType(request.type());
            tags = parseFoodTags(request.foodTags());
        } catch (Exception ex) {
            return ResponseEntity.badRequest().build();
        }

        AddDishToDraftsCommand cmd = new AddDishToDraftsCommand(
                restaurantId,
                request.name(),
                type,
                tags,
                request.description(),
                request.price(),
                request.picture()
        );

        try {
            OwnerRestaurantDto restaurant = addDishToDraftsUseCase.addDishToDrafts(cmd);
            return ResponseEntity.ok(restaurant);
        } catch (RestaurantNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (DishNameNotUniqueException e) {
            return ResponseEntity.status(409).build();
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @PreAuthorize("hasAuthority('owner') and @restaurantOwnershipSecurity.isOwner(authentication.name, #restaurantId)")
    @PutMapping("/restaurants/{restaurantId}/dishes/{dishId}")
    public ResponseEntity<OwnerRestaurantDto> updateDraftDish(@PathVariable UUID restaurantId, @PathVariable UUID dishId, @RequestBody UpdateDishRequest request) {
        Type type;
        List<FoodTag> tags;
        try {
            type = parseType(request.type());
            tags = parseFoodTags(request.foodTags());
        } catch (Exception ex) {
            return ResponseEntity.badRequest().build();
        }

        UpdateDraftDishCommand cmd = new UpdateDraftDishCommand(
                restaurantId,
                dishId,
                request.name(),
                type,
                tags,
                request.description(),
                request.price(),
                request.picture()
        );

        try {
            OwnerRestaurantDto restaurant = updateDraftDishUseCase.updateDraftDish(cmd);
            return ResponseEntity.ok(restaurant);
        } catch (RestaurantNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (DishNameNotUniqueException e) {
            return ResponseEntity.status(409).build();
        } catch (InvalidDishStatusTransitionException | DishNotFoundException e) {
            return ResponseEntity.status(400).build();
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @PreAuthorize("hasAuthority('owner') and @restaurantOwnershipSecurity.isOwner(authentication.name, #restaurantId)")
    @PostMapping("/restaurants/{restaurantId}/dishes/{dishId}/publish")
    public ResponseEntity<OwnerRestaurantDto> publishDish(@PathVariable UUID restaurantId, @PathVariable UUID dishId) {
        PublishDishCommand cmd = new PublishDishCommand(restaurantId, dishId);
        try {
            OwnerRestaurantDto restaurant = publishDishUseCase.publishDish(cmd);
            return ResponseEntity.ok(restaurant);
        } catch (RestaurantNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (TooManyPublishedDishesException e) {
            return ResponseEntity.status(409).build();
        } catch (InvalidDishStatusTransitionException | DishNotFoundException e) {
            return ResponseEntity.status(400).build();
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @PreAuthorize("hasAuthority('owner') and @restaurantOwnershipSecurity.isOwner(authentication.name, #restaurantId)")
    @PostMapping("/restaurants/{restaurantId}/dishes/{dishId}/unpublish")
    public ResponseEntity<OwnerRestaurantDto> unpublishDish(@PathVariable UUID restaurantId, @PathVariable UUID dishId) {
        UnpublishDishCommand cmd = new UnpublishDishCommand(restaurantId, dishId);
        try {
            OwnerRestaurantDto restaurant = unpublishDishUseCase.unpublishDish(cmd);
            return ResponseEntity.ok(restaurant);
        } catch (RestaurantNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (InvalidDishStatusTransitionException | DishNotFoundException e) {
            return ResponseEntity.status(400).build();
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @PreAuthorize("hasAuthority('owner') and @restaurantOwnershipSecurity.isOwner(authentication.name, #restaurantId)")
    @PostMapping("/restaurants/{restaurantId}/dishes/{dishId}/out-of-stock")
    public ResponseEntity<OwnerRestaurantDto> markOutOfStock(@PathVariable UUID restaurantId, @PathVariable UUID dishId) {
        MarkDishOutOfStockCommand cmd = new MarkDishOutOfStockCommand(restaurantId, dishId);
        try {
            OwnerRestaurantDto restaurant = markOutOfStockUseCase.markOutOfStock(cmd);
            return ResponseEntity.ok(restaurant);
        } catch (RestaurantNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (InvalidDishStatusTransitionException | DishNotFoundException e) {
            return ResponseEntity.status(400).build();
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @PreAuthorize("hasAuthority('owner') and @restaurantOwnershipSecurity.isOwner(authentication.name, #restaurantId)")
    @PostMapping("/restaurants/{restaurantId}/dishes/{dishId}/restock")
    public ResponseEntity<OwnerRestaurantDto> restockDish(@PathVariable UUID restaurantId, @PathVariable UUID dishId) {
        RestockDishCommand cmd = new RestockDishCommand(restaurantId, dishId);
        try {
            OwnerRestaurantDto restaurant = restockDishUseCase.restockDish(cmd);
            return ResponseEntity.ok(restaurant);
        } catch (RestaurantNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (InvalidDishStatusTransitionException | DishNotFoundException e) {
            return ResponseEntity.status(400).build();
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @PreAuthorize("hasAuthority('owner') and @restaurantOwnershipSecurity.isOwner(authentication.name, #restaurantId)")
    @PostMapping("/restaurants/{restaurantId}/open")
    public ResponseEntity<OwnerRestaurantDto> setRestaurantOpen(@PathVariable UUID restaurantId, @RequestBody SetRestaurantOpenRequest request) {
        SetRestaurantOpenCommand cmd = new SetRestaurantOpenCommand(restaurantId, request.open());
        try {
            OwnerRestaurantDto restaurant = setRestaurantOpenUseCase.setRestaurantOpen(cmd);
            return ResponseEntity.ok(restaurant);
        } catch (RestaurantNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @PreAuthorize("hasAuthority('owner') and @restaurantOwnershipSecurity.isOwner(authentication.name, #restaurantId)")
    @PostMapping("/restaurants/{restaurantId}/dishes/apply-pending")
    public ResponseEntity<OwnerRestaurantDto> applyAllPendingDishChanges(@PathVariable UUID restaurantId) {
        ApplyAllPendingDishChangesCommand cmd = new ApplyAllPendingDishChangesCommand(restaurantId);
        try {
            OwnerRestaurantDto restaurant = applyAllPendingDishChangesUseCase.applyAllPendingDishChanges(cmd);
            return ResponseEntity.ok(restaurant);
        } catch (RestaurantNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (TooManyPublishedDishesException e) {
            return ResponseEntity.status(409).build();
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @PreAuthorize("hasAuthority('owner') and @restaurantOwnershipSecurity.isOwner(authentication.name, #restaurantId)")
    @PostMapping("/restaurants/{restaurantId}/dishes/schedule-changes")
    public ResponseEntity<ScheduleDishChangesResponse> scheduleDishChanges(@PathVariable UUID restaurantId, @RequestBody ScheduleDishChangesRequest request) {
        try {
            var changes = request.changes().stream()
                    .map(i -> new ScheduleDishChangesUseCase.ChangeItem(i.dishId(), switch (i.action()) {
                        case PUBLISH -> ScheduleDishChangesUseCase.Action.PUBLISH;
                        case UNPUBLISH -> ScheduleDishChangesUseCase.Action.UNPUBLISH;
                    }))
                    .toList();
            var cmd = new ScheduleDishChangesCommand(
                    restaurantId,
                    request.scheduledAt(),
                    changes
            );
            UUID batchId = scheduleDishChangesUseCase.schedule(cmd);
            return ResponseEntity.accepted().body(new ScheduleDishChangesResponse(batchId));
        } catch (RestaurantNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (InvalidScheduleDishChangesRequestException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("/restaurants/{restaurantId}")
    public ResponseEntity<RestaurantDto> findById(@PathVariable UUID restaurantId) {
        Optional<RestaurantDto> restaurant = findRestaurantByIdQuery.findById(restaurantId);
        return restaurant.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/restaurants/search")
    public ResponseEntity<List<RestaurantDto>> search(
            @RequestParam(required = false) kdg.be.prog6.restaurant.domain.Cuisine cuisine,
            @RequestParam(required = false) String priceRange,
            @RequestParam(required = false) Double maxDistanceKm,
            @RequestParam(required = false) Integer maxEstimatedMinutes,
            @RequestParam(required = false) Double originLat,
            @RequestParam(required = false) Double originLng
        ) {
        var criteria = new FindRestaurantsQuery.Criteria(
                Optional.ofNullable(cuisine),
                Optional.ofNullable(priceRange),
                Optional.ofNullable(maxDistanceKm),
                Optional.ofNullable(maxEstimatedMinutes),
                Optional.ofNullable(originLat),
                Optional.ofNullable(originLng)
        );
        var matches = findRestaurantsQuery.find(criteria);
        return ResponseEntity.ok(matches);
    }

    @GetMapping("/restaurants/{restaurantId}/menu")
    public ResponseEntity<List<DishDto>> findMenu(
            @PathVariable UUID restaurantId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) List<String> foodTags,
            @RequestParam(required = false, defaultValue = "NAME_ASC") String sortBy
    ) {
        Type parsedType = null;
        List<FoodTag> parsedTags = null;
        FindMenuQuery.SortBy parsedSortBy;

        try {
            if (type != null) {
                parsedType = parseType(type);
            }
            if (foodTags != null && !foodTags.isEmpty()) {
                parsedTags = parseFoodTags(foodTags);
            }
            parsedSortBy = FindMenuQuery.SortBy.valueOf(sortBy.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }

        var criteria = new FindMenuQuery.Criteria(
                Optional.ofNullable(parsedType),
                Optional.ofNullable(parsedTags),
                Optional.of(parsedSortBy)
        );

        List<DishDto> menu = findMenuQuery.find(restaurantId, criteria);
        return ResponseEntity.ok(menu);
    }

    @GetMapping("/restaurants/{restaurantId}/price-evolution")
    public ResponseEntity<List<GetPriceEvolutionQuery.PriceEvolutionDto>> getPriceEvolution(@PathVariable UUID restaurantId) {
        var history = getPriceEvolutionQuery.getHistory(restaurantId);
        return ResponseEntity.ok(history);
    }

    @GetMapping("/cuisines")
    public ResponseEntity<List<String>> getCuisines() {
        return ResponseEntity.ok(getCuisinesQuery.getAll());
    }

    @GetMapping("/foodtags")
    public ResponseEntity<List<String>> getFoodTags() {
        return ResponseEntity.ok(getFoodTagsQuery.getAll());
    }

    @PreAuthorize("hasAuthority('owner')")
    @GetMapping("/owner/restaurant")
    public ResponseEntity<OwnerRestaurantDto> findOwnerRestaurant(@AuthenticationPrincipal Jwt jwt) {
        UUID ownerIdFromToken;
        try {
            ownerIdFromToken = UUID.fromString(jwt.getSubject());
        } catch (Exception ex) {
            return ResponseEntity.status(401).build();
        }

        return this.findOwnerRestaurantByOwnerIdQuery.findByOwnerId(ownerIdFromToken)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
