package com.bit.backend.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

// JSON shape for collection requests
public class CollectionRequestDto {
    private Long id;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String requestCode;         // generated, returned only

    private Long customerId;            // optional: empty means the logged-in customer

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String customerName;        // returned only

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String requestType;                 // House or Restaurant, set by the system

    private String pickupAddress;               // empty means the customer's address
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Long zoneId;                        // empty means the customer's zone

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String zoneName;                    // returned only

    private LocalDate preferredDate;            // 2027-02-01
    private LocalTime preferredTimeFrom;        // 09:00
    private LocalTime preferredTimeTo;          // 12:00
    private BigDecimal estimatedWeightKg;
    private String notes;
    private String priority;                    // Low, Normal, High, Urgent

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private StatusDto status;                   // changed only by actions such as cancel

    public CollectionRequestDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRequestCode() { return requestCode; }
    public void setRequestCode(String requestCode) { this.requestCode = requestCode; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getRequestType() { return requestType; }
    public void setRequestType(String requestType) { this.requestType = requestType; }
    public String getPickupAddress() { return pickupAddress; }
    public void setPickupAddress(String pickupAddress) { this.pickupAddress = pickupAddress; }
    public BigDecimal getLatitude() { return latitude; }
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }
    public BigDecimal getLongitude() { return longitude; }
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }
    public Long getZoneId() { return zoneId; }
    public void setZoneId(Long zoneId) { this.zoneId = zoneId; }
    public String getZoneName() { return zoneName; }
    public void setZoneName(String zoneName) { this.zoneName = zoneName; }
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
    public StatusDto getStatus() { return status; }
    public void setStatus(StatusDto status) { this.status = status; }

}
