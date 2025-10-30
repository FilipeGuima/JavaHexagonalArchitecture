package kdg.be.prog6.order.adapter.out;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "orders", schema = "ordering")
public class OrderJpaEntity {

    @Id
    private UUID id;

    private UUID restaurantId;

    @Column(nullable = false)
    private String customerName;

    @Column(nullable = false)
    private String customerEmail;

    private String pickupStreet;
    private String pickupHouseNumber;
    private String pickupPostalCode;
    private String pickupCity;
    private String pickupCountry;

    private double pickupLat;
    private double pickupLng;

    private String dropoffStreet;
    private String dropoffHouseNumber;
    private String dropoffPostalCode;
    private String dropoffCity;
    private String dropoffCountry;

    private double dropoffLat;
    private double dropoffLng;

    private Double courierLat;
    private Double courierLng;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "order_items", schema = "ordering", joinColumns = @JoinColumn(name = "order_id"))
    private List<OrderItemEmbeddable> items;

    private String status;

    private Instant createdAt;
    private Instant updatedAt;

    @Column(name = "rejection_reason")
    private String rejectionReason;

    protected OrderJpaEntity() {}

    public OrderJpaEntity(
            UUID id,
            UUID restaurantId,
            String customerName,
            String customerEmail,
            String pickupStreet,
            String pickupHouseNumber,
            String pickupPostalCode,
            String pickupCity,
            String pickupCountry,
            double pickupLat,
            double pickupLng,
            String dropoffStreet,
            String dropoffHouseNumber,
            String dropoffPostalCode,
            String dropoffCity,
            String dropoffCountry,
            double dropoffLat,
            double dropoffLng,
            List<OrderItemEmbeddable> items,
            String status,
            Instant createdAt,
            Instant updatedAt,
            String rejectionReason
    ) {
        this.id = id;
        this.restaurantId = restaurantId;
        this.customerName = customerName;
        this.customerEmail = customerEmail;
        this.pickupStreet = pickupStreet;
        this.pickupHouseNumber = pickupHouseNumber;
        this.pickupPostalCode = pickupPostalCode;
        this.pickupCity = pickupCity;
        this.pickupCountry = pickupCountry;
        this.pickupLat = pickupLat;
        this.pickupLng = pickupLng;
        this.dropoffStreet = dropoffStreet;
        this.dropoffHouseNumber = dropoffHouseNumber;
        this.dropoffPostalCode = dropoffPostalCode;
        this.dropoffCity = dropoffCity;
        this.dropoffCountry = dropoffCountry;
        this.dropoffLat = dropoffLat;
        this.dropoffLng = dropoffLng;
        this.items = items;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.rejectionReason = rejectionReason;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getRestaurantId() { return restaurantId; }
    public void setRestaurantId(UUID restaurantId) { this.restaurantId = restaurantId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }

    public String getPickupStreet() { return pickupStreet; }
    public void setPickupStreet(String pickupStreet) { this.pickupStreet = pickupStreet; }
    public String getPickupHouseNumber() { return pickupHouseNumber; }
    public void setPickupHouseNumber(String pickupHouseNumber) { this.pickupHouseNumber = pickupHouseNumber; }
    public String getPickupPostalCode() { return pickupPostalCode; }
    public void setPickupPostalCode(String pickupPostalCode) { this.pickupPostalCode = pickupPostalCode; }
    public String getPickupCity() { return pickupCity; }
    public void setPickupCity(String pickupCity) { this.pickupCity = pickupCity; }
    public String getPickupCountry() { return pickupCountry; }
    public void setPickupCountry(String pickupCountry) { this.pickupCountry = pickupCountry; }
    public double getPickupLat() { return pickupLat; }
    public void setPickupLat(double pickupLat) { this.pickupLat = pickupLat; }
    public double getPickupLng() { return pickupLng; }
    public void setPickupLng(double pickupLng) { this.pickupLng = pickupLng; }

    public String getDropoffStreet() { return dropoffStreet; }
    public void setDropoffStreet(String dropoffStreet) { this.dropoffStreet = dropoffStreet; }
    public String getDropoffHouseNumber() { return dropoffHouseNumber; }
    public void setDropoffHouseNumber(String dropoffHouseNumber) { this.dropoffHouseNumber = dropoffHouseNumber; }
    public String getDropoffPostalCode() { return dropoffPostalCode; }
    public void setDropoffPostalCode(String dropoffPostalCode) { this.dropoffPostalCode = dropoffPostalCode; }
    public String getDropoffCity() { return dropoffCity; }
    public void setDropoffCity(String dropoffCity) { this.dropoffCity = dropoffCity; }
    public String getDropoffCountry() { return dropoffCountry; }
    public void setDropoffCountry(String dropoffCountry) { this.dropoffCountry = dropoffCountry; }
    public double getDropoffLat() { return dropoffLat; }
    public void setDropoffLat(double dropoffLat) { this.dropoffLat = dropoffLat; }
    public double getDropoffLng() { return dropoffLng; }
    public void setDropoffLng(double dropoffLng) { this.dropoffLng = dropoffLng; }

    public Double getCourierLat() { return courierLat; }
    public void setCourierLat(Double courierLat) { this.courierLat = courierLat; }
    public Double getCourierLng() { return courierLng; }
    public void setCourierLng(Double courierLng) { this.courierLng = courierLng; }

    public List<OrderItemEmbeddable> getItems() { return items; }
    public void setItems(List<OrderItemEmbeddable> items) { this.items = items; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
}
