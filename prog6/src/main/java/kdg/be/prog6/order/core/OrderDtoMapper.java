package kdg.be.prog6.order.core;

import kdg.be.prog6.order.adapter.in.response.OrderDto;
import kdg.be.prog6.order.domain.Order;

final class OrderDtoMapper {
    private OrderDtoMapper() {}

    static OrderDto toDto(Order order) {
        return new OrderDto(
                order.getOrderId().uuid(),
                order.getRestaurantId(),
                order.getCustomerName(),
                order.getPickupAddress(),
                order.getPickupCoordinates(),
                order.getDeliveryAddress(),
                order.getDeliveryCoordinates(),
                order.getStatus(),
                order.getCreatedAt(),
                order.getUpdatedAt(),
                order.getRejectionReason(),
                order.getCourierLocation()
        );
    }
}
