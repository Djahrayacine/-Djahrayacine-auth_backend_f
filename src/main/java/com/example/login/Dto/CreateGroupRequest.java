// src/main/java/com/example/login/Dto/CreateGroupRequest.java
package com.example.login.Dto;

import java.util.List;

public class CreateGroupRequest {
    private String name;
    private String description;
    private List<String> accessiblePages;

    // Constructors
    public CreateGroupRequest() {}

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<String> getAccessiblePages() { return accessiblePages; }
    public void setAccessiblePages(List<String> accessiblePages) { this.accessiblePages = accessiblePages; }
}