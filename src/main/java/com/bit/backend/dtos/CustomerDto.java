package com.bit.backend.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.databind.JsonNode;

// JSON shape for customer
public class CustomerDto {
    private Long id;
    private String customerCode;
    private Long userId;            // login account (required on create)

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String userLogin;       // returned only

    private String fullName;        // person, or business name for a restaurant
    private String profileType;     // Citizen, HouseOwner, Restaurant
    private String phone;
    private String email;
    private String address;
    private Long zoneId;            // home or business zone

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String zoneName;        // returned only

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private int ecoPoints;       // returned only, never edited here

    private StatusDto status;

    public CustomerDto() {}

    public Long getId() { return id; }
    public String getCustomerCode() { return customerCode; }
    public void setCustomerCode(String customerCode) { this.customerCode = customerCode; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getUserLogin() { return userLogin; }
    public void setUserLogin(String userLogin) { this.userLogin = userLogin; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getProfileType() { return profileType; }
    public void setProfileType(String profileType) { this.profileType = profileType; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public Long getZoneId() { return zoneId; }
    public void setZoneId(Long zoneId) { this.zoneId = zoneId; }
    public String getZoneName() { return zoneName; }
    public void setZoneName(String zoneName) { this.zoneName = zoneName; }
    public int getEcoPoints() { return ecoPoints; }
    public void setEcoPoints(int ecoPoints) { this.ecoPoints = ecoPoints; }
    public StatusDto getStatus() { return status; }
    public void setStatus(StatusDto status) { this.status = status; }

    /** Accepts status as a number (1) or an object
     * ({ "id": 1 })
     */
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
