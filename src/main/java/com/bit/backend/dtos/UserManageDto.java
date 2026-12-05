package com.bit.backend.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;

// JSON shape for user management
public class UserManageDto {
    private Long id;
    private String firstName;
    private String lastName;
    private String login;

    // Accepted from the client, never returned
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    // Privilege group (role) of the user
    private Long groupId;

    // Returned only, filled by the service
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String groupName;

    public UserManageDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id =id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Long getGroupId() { return groupId; }
    public void setGroupId(Long groupId) { this.groupId = groupId; }
    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }
}
