package kdg.be.prog6.order.adapter.in;

import kdg.be.prog6.order.adapter.in.request.PlaceOrderRequest;
import kdg.be.prog6.order.adapter.in.request.RejectOrderRequest;
import kdg.be.prog6.order.adapter.in.response.OrderDto;
import kdg.be.prog6.order.port.in.*;
import kdg.be.prog6.common.exceptions.InvalidCoordinatesException;
import kdg.be.prog6.common.Address;
import kdg.be.prog6.common.Coordinates;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
public class OrderController {

    private final PlaceOrderUseCase placeOrderUseCase;
    private final AcceptOrderUseCase acceptOrderUseCase;
    private final RejectOrderUseCase rejectOrderUseCase;
    private final MarkOrderReadyUseCase markOrderReadyUseCase;
    private final FindOrderByIdQuery findOrderByIdQuery;
    private final FindAllOrdersQuery findAllOrdersQuery;
    private final MarkOrderPickedUpUseCase markOrderPickedUpUseCase;
    private final MarkOrderDeliveredUseCase markOrderDeliveredUseCase;
    private final EstimateDeliveryTimeQuery estimateDeliveryTimeQuery;

    public OrderController(PlaceOrderUseCase placeOrderUseCase,
                           AcceptOrderUseCase acceptOrderUseCase,
                           RejectOrderUseCase rejectOrderUseCase,
                           MarkOrderReadyUseCase markOrderReadyUseCase,
                           FindOrderByIdQuery findOrderByIdQuery,
                           FindAllOrdersQuery findAllOrdersQuery,
                           MarkOrderPickedUpUseCase markOrderPickedUpUseCase,
                           MarkOrderDeliveredUseCase markOrderDeliveredUseCase,
                           EstimateDeliveryTimeQuery estimateDeliveryTimeQuery) {
        this.placeOrderUseCase = placeOrderUseCase;
        this.acceptOrderUseCase = acceptOrderUseCase;
        this.rejectOrderUseCase = rejectOrderUseCase;
        this.markOrderReadyUseCase = markOrderReadyUseCase;
        this.findOrderByIdQuery = findOrderByIdQuery;
        this.findAllOrdersQuery = findAllOrdersQuery;
        this.markOrderPickedUpUseCase = markOrderPickedUpUseCase;
        this.markOrderDeliveredUseCase = markOrderDeliveredUseCase;
        this.estimateDeliveryTimeQuery = estimateDeliveryTimeQuery;
    }

    @PostMapping("/orders")
    public ResponseEntity<OrderDto> placeOrder(@RequestBody PlaceOrderRequest request) {
        try {
            var basket = request.basket() == null ? java.util.List.<PlaceOrderCommand.BasketItem>of() :
                    request.basket().stream()
                            .map(i -> new PlaceOrderCommand.BasketItem(i.dishId(), i.quantity()))
                            .toList();
            var address = new Address(
                    request.dropoffStreet(),
                    request.dropoffHouseNumber(),
                    request.dropoffPostalCode(),
                    request.dropoffCity(),
                    request.dropoffCountry()
            );
            var coords = new Coordinates(request.dropoffLat(), request.dropoffLng());
            var cmd = new PlaceOrderCommand(
                    request.restaurantId(),
                    request.customerName(),
                    request.customerEmail(),
                    address,
                    coords,
                    basket
            );
            OrderDto order = placeOrderUseCase.placeOrder(cmd);
            return ResponseEntity.ok(order);
        } catch (InvalidCoordinatesException e) {
            return ResponseEntity.badRequest().build();
        } catch (kdg.be.prog6.order.domain.exceptions.InvalidBasketException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/orders")
    public ResponseEntity<List<OrderDto>> findAll() {
        List<OrderDto> dtos = this.findAllOrdersQuery.findAll();
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/orders/{orderId}")
    public ResponseEntity<OrderDto> findById(@PathVariable UUID orderId) {
        Optional<OrderDto> order = findOrderByIdQuery.findById(orderId);
        return order.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PreAuthorize("hasAuthority('owner') and @orderOwnershipSecurity.isOwner(authentication.name, #orderId)")
    @PostMapping("/orders/{orderId}/accept")
    public ResponseEntity<OrderDto> accept(@PathVariable UUID orderId) {
        try {
            OrderDto order = acceptOrderUseCase.acceptOrder(new AcceptOrderCommand(orderId));
            return ResponseEntity.ok(order);
        } catch (kdg.be.prog6.order.domain.exceptions.OrderNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (kdg.be.prog6.order.domain.exceptions.InvalidOrderStatusTransitionException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @PreAuthorize("hasAuthority('owner') and @orderOwnershipSecurity.isOwner(authentication.name, #orderId)")
    @PostMapping("/orders/{orderId}/reject")
    public ResponseEntity<OrderDto> reject(@PathVariable UUID orderId, @RequestBody RejectOrderRequest request) {
        try {
            OrderDto order = rejectOrderUseCase.rejectOrder(new RejectOrderCommand(orderId, request.reason()));
            return ResponseEntity.ok(order);
        } catch (kdg.be.prog6.order.domain.exceptions.OrderNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (kdg.be.prog6.order.domain.exceptions.InvalidOrderStatusTransitionException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @PreAuthorize("hasAuthority('owner') and @orderOwnershipSecurity.isOwner(authentication.name, #orderId)")
    @PostMapping("/orders/{orderId}/ready")
    public ResponseEntity<OrderDto> markReady(@PathVariable UUID orderId) {
        try {
            OrderDto order = markOrderReadyUseCase.markReady(new MarkOrderReadyCommand(orderId));
            return ResponseEntity.ok(order);
        } catch (kdg.be.prog6.order.domain.exceptions.OrderNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (kdg.be.prog6.order.domain.exceptions.InvalidOrderStatusTransitionException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @PreAuthorize("hasAuthority('owner') and @orderOwnershipSecurity.isOwner(authentication.name, #orderId)")
    @PostMapping("/orders/{orderId}/dispatch")
    public ResponseEntity<OrderDto> dispatch(@PathVariable UUID orderId) {
        try {
            OrderDto order = markOrderPickedUpUseCase.markPickedUp(orderId);
            return ResponseEntity.ok(order);
        } catch (kdg.be.prog6.order.domain.exceptions.OrderNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (kdg.be.prog6.order.domain.exceptions.InvalidOrderStatusTransitionException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @PreAuthorize("hasAuthority('owner') and @orderOwnershipSecurity.isOwner(authentication.name, #orderId)")
    @PostMapping("/orders/{orderId}/deliver")
    public ResponseEntity<OrderDto> deliver(@PathVariable UUID orderId) {
        try {
            OrderDto order = markOrderDeliveredUseCase.markDelivered(orderId);
            return ResponseEntity.ok(order);
        } catch (kdg.be.prog6.order.domain.exceptions.OrderNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (kdg.be.prog6.order.domain.exceptions.InvalidOrderStatusTransitionException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    public record EstimateResponse(long busynessFactor, double distanceKm, int travelMinutes, int estimatedMinutes) {}

    @GetMapping("/orders/estimate")
    public ResponseEntity<EstimateResponse> estimate(
            @RequestParam UUID restaurantId,
            @RequestParam double restaurantLat,
            @RequestParam double restaurantLng,
            @RequestParam double customerLat,
            @RequestParam double customerLng
    ) {
        var result = estimateDeliveryTimeQuery.estimate(restaurantId, restaurantLat, restaurantLng, customerLat, customerLng);
        return ResponseEntity.ok(new EstimateResponse(result.busynessFactor(), result.distanceKm(), result.travelMinutes(), result.estimatedMinutes()));
    }
}
