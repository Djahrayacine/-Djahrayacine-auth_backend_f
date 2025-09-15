package com.example.login.Dto;

import java.util.Set;

public class JwtResponse {
    private String token;
    private String username;
    private Set<String> groups;
    private Set<String> accessiblePages;

    public JwtResponse(String token, String username, Set<String> groups, Set<String> accessiblePages) {
        this.token = token;
        this.username = username;
        this.groups = groups;
        this.accessiblePages = accessiblePages;
    }

    // Getters and Setters
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public Set<String> getGroups() { return groups; }
    public void setGroups(Set<String> groups) { this.groups = groups; }

    public Set<String> getAccessiblePages() { return accessiblePages; }
    public void setAccessiblePages(Set<String> accessiblePages) { this.accessiblePages = accessiblePages; }
}