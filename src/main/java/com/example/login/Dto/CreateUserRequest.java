// src/main/java/com/example/login/Dto/CreateUserRequest.java
package com.example.login.Dto;

import java.util.List;

public class CreateUserRequest {
    private String username;
    private String password;
    private List<Long> selectedGroups;

    // Constructors
    public CreateUserRequest() {}

    // Getters and Setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public List<Long> getSelectedGroups() { return selectedGroups; }
    public void setSelectedGroups(List<Long> selectedGroups) { this.selectedGroups = selectedGroups; }
}