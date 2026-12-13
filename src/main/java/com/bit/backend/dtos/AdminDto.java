package com.bit.backend.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.databind.JsonNode;

// JSON shape for administrators
public class AdminDto {
    private Long id;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String adminCode;                   // generated, returned only

    private Long userId;                        // login account (required on create)

    // Taken from the user account, returned only
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String userLogin;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String firstName;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String lastName;

    private String phone;
    private StatusDto status;

    public AdminDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getAdminCode() { return adminCode; }
    public void setAdminCode(String adminCode) { this.adminCode = adminCode; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getUserLogin() { return userLogin; }
    public void setUserLogin(String userLogin) { this.userLogin = userLogin; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public StatusDto getStatus() { return status; }
    public void setStatus(StatusDto status) { this.status = status; }

    /** Accepts status as a number (1) or an object ({ "id": 1 }). */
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
