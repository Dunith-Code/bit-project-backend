package com.bit.backend.entities;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

// Pickup booking by a house owner or restaurant (Module 11)
@Entity
@Table(name = "collection_request")
public class CollectionRequestEntity extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "request_code")
    private String requestCode;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "customer_id", nullable = false)
    private CustomerEntity customer;

    // House or Restaurant (taken from the customer's profile)
    @Column(name = "request_type", nullable = false)
    private String requestType;

    @Column(name = "pickup_address", nullable = false)
    private String pickupAddress;

    @Column(name = "latitude", nullable = false)
    private BigDecimal latitude;

    @Column(name = "longitude", nullable = false)
    private BigDecimal longitude;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "zone_id", nullable = false)
    private ServiceZoneEntity zone;

    @Column(name = "preferred_date", nullable = false)
    private LocalDate preferredDate;

    @Column(name = "preferred_time_from", nullable = false)
    private LocalTime preferredTimeFrom;

    @Column(name = "preferred_time_to", nullable = false)
    private LocalTime preferredTimeTo;

    @Column(name = "estimated_weight_kg", nullable = false, precision = 10, scale = 2)
    private BigDecimal estimatedWeightKg;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    // Low, Normal, High or Urgent
    @Column(name = "priority", nullable = false)
    private String priority = "Normal";

    // New, Scheduled, Job Created or Cancelled
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "status_id", nullable = false)
    private StatusEntity status;

    public CollectionRequestEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRequestCode() { return requestCode; }
    public void setRequestCode(String requestCode) { this.requestCode = requestCode; }
    public CustomerEntity getCustomer() { return customer; }
    public void setCustomer(CustomerEntity customer) { this.customer = customer; }
    public String getRequestType() { return requestType; }
    public void setRequestType(String requestType) { this.requestType = requestType; }
    public String getPickupAddress() { return pickupAddress; }
    public void setPickupAddress(String pickupAddress) { this.pickupAddress = pickupAddress; }
    public BigDecimal getLatitude() { return latitude; }
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }
    public BigDecimal getLongitude() { return longitude; }
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }
    public ServiceZoneEntity getZone() { return zone; }
    public void setZone(ServiceZoneEntity zone) { this.zone = zone; }
    public LocalDate getPreferredDate() { return preferredDate; }
    public void setPreferredDate(LocalDate preferredDate) { this.preferredDate = preferredDate; }
    public LocalTime getPreferredTimeFrom() { return preferredTimeFrom; }
    public void setPreferredTimeFrom(LocalTime preferredTimeFrom) { this.preferredTimeFrom = preferredTimeFrom; }
    public LocalTime getPreferredTimeTo() { return preferredTimeTo; }
    public void setPreferredTimeTo(LocalTime preferredTimeTo) { this.preferredTimeTo = preferredTimeTo; }
    public BigDecimal getEstimatedWeightKg() { return estimatedWeightKg; }
    public void setEstimatedWeightKg(BigDecimal estimatedWeightKg) { this.estimatedWeightKg = estimatedWeightKg; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public StatusEntity getStatus() { return status; }
    public void setStatus(StatusEntity status) { this.status = status; }
}
