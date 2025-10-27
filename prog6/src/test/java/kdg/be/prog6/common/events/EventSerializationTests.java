package kdg.be.prog6.common.events;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import kdg.be.prog6.common.Address;
import kdg.be.prog6.common.Coordinates;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class EventSerializationTests {

    @Autowired
    ObjectMapper objectMapper;

    @Test
    void orderAcceptedEvent_serializes_in_expected_shape() throws Exception {
        UUID orderId = UUID.randomUUID();
        UUID restaurantId = UUID.randomUUID();
        Address pickup = new Address("Main St", "10", "2000", "Antwerp", "BE");
        Coordinates pickupC = new Coordinates(51.22, 4.40);
        Address dropoff = new Address("Broadway", "20A", "10001", "NYC", "US");
        Coordinates dropoffC = new Coordinates(40.71, -74.00);

        OrderAcceptedEvent event = new OrderAcceptedEvent(orderId, restaurantId, pickup, pickupC, dropoff, dropoffC);

        String json = objectMapper.writeValueAsString(event);
        JsonNode root = objectMapper.readTree(json);

        assertThat(root.get("eventId").asText()).isNotBlank();
        assertThat(root.get("occurredAt").isTextual()).isTrue();
        assertThat(root.get("occurredAt").asText()).matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}");
        assertThat(UUID.fromString(root.get("orderId").asText())).isEqualTo(orderId);
        assertThat(UUID.fromString(root.get("restaurantId").asText())).isEqualTo(restaurantId);
        assertThat(root.get("pickupAddress").get("street").asText()).isEqualTo("Main St");
        assertThat(root.get("pickupCoordinates").get("lat").asDouble()).isEqualTo(51.22);
        assertThat(root.get("dropoffAddress").get("city").asText()).isEqualTo("NYC");
        assertThat(root.get("dropoffCoordinates").get("lng").asDouble()).isEqualTo(-74.00);
    }

    @Test
    void orderReadyEvent_field_mapping_and_date_format() throws Exception {
        UUID orderId = UUID.randomUUID();
        UUID restaurantId = UUID.randomUUID();

        OrderReadyForPickupEvent event = new OrderReadyForPickupEvent(orderId, restaurantId);
        String json = objectMapper.writeValueAsString(event);
        JsonNode root = objectMapper.readTree(json);

        assertThat(UUID.fromString(root.get("orderId").asText())).isEqualTo(orderId);
        assertThat(UUID.fromString(root.get("restaurantId").asText())).isEqualTo(restaurantId);
        assertThat(root.get("occurredAt").isTextual()).isTrue();
        assertThat(root.get("occurredAt").asText()).matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}");
    }
}

