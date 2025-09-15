package com.example.login.Models;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "groups")
public class Group {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String name;

    private String description;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "group_accessible_pages")
    @Column(name = "page")
    private Set<String> accessiblePages = new HashSet<>();

    // Constructors
    public Group() {}

    public Group(String name, String description) {
        this.name = name;
        this.description = description;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Set<String> getAccessiblePages() { return accessiblePages; }
    public void setAccessiblePages(Set<String> accessiblePages) { this.accessiblePages = accessiblePages; }
}