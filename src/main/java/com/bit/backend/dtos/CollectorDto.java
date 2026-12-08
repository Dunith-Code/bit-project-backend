package com.bit.backend.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.databind.JsonNode;

import java.math.BigDecimal;

// JSON shape for collectors
public class CollectorDto {
    private Long id;
    private String collectorCode;
    private Long userId;                       // the login account (required on create)

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String userLogin;                  // returned only

    private String fullName;
    private String phone;
    private String companyName;
    private String vehicleType;                // Bike, Three-wheeler, Van, Truck
    private String vehicleNumber;
    private BigDecimal maxCapacityKg;
    private BigDecimal rating;                 // 0 to 5
    private StatusDto status;
    private boolean specialLicense;        // holds a licence for hazardous or medical waste

    public CollectorDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCollectorCode() { return collectorCode; }
    public void setCollectorCode(String collectorCode) { this.collectorCode = collectorCode; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getUserLogin() { return userLogin; }
    public void setUserLogin(String userLogin) { this.userLogin = userLogin; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getVehicleType() { return vehicleType; }
    public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }
    public String getVehicleNumber() { return vehicleNumber; }
    public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }
    public BigDecimal getMaxCapacityKg() { return maxCapacityKg; }
    public void setMaxCapacityKg(BigDecimal maxCapacityKg) { this.maxCapacityKg = maxCapacityKg; }
    public BigDecimal getRating() { return rating; }
    public void setRating(BigDecimal rating) { this.rating = rating; }
    public StatusDto getStatus() { return status; }
    public void setStatus(StatusDto status) { this.status = status; }
    public boolean isSpecialLicense() { return specialLicense; }
    public void setSpecialLicense(boolean specialLicense) { this.specialLicense = specialLicense; }

    // Accepts status as a number (1) or an object ({ "id": 1 })
    @JsonSetter("status")
    public void setStatusFromJson(JsonNode node) {
        if (node == null || node.isNull()) { this.status = null; return; }
        StatusDto dto = new StatusDto();
        if (node.isNumber() || node.isTextual()) {
            dto.setId(node.asLong());
        } else if (node.isObject()) {
            if (node.hasNonNull("id")) dto.setId(node.get("id").asLong());
            if (node.hasNonNull("name")) dto.setName(node.get("name").asText());
        }
        this.status = dto;
    }

}
