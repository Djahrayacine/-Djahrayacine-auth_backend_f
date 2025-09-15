// AdminController.java
package com.example.login.Controllers;

import com.example.login.Dto.CreateGroupRequest;
import com.example.login.Dto.CreateUserRequest;
import com.example.login.Models.User;
import com.example.login.Models.Group;
import com.example.login.Repositories.UserRepository;
import com.example.login.Repositories.GroupRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Get all users
    @GetMapping("/users")
    @PreAuthorize("hasAuthority('GROUP_ADMIN')")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userRepository.findAll());
    }

    // Create user
    @PostMapping("/users")
    @PreAuthorize("hasAuthority('GROUP_ADMIN')")
    public ResponseEntity<?> createUser(@RequestBody CreateUserRequest request) {
        try {
            User user = new User();
            user.setUsername(request.getUsername());
            user.setPassword(passwordEncoder.encode(request.getPassword()));

            Set<Group> groups = new HashSet<>();
            for (Long groupId : request.getSelectedGroups()) {
                groupRepository.findById(groupId).ifPresent(groups::add);
            }
            user.setGroups(groups);

            userRepository.save(user);
            return ResponseEntity.ok("User created successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error creating user");
        }
    }

    // Delete user
    @DeleteMapping("/users/{id}")
    @PreAuthorize("hasAuthority('GROUP_ADMIN')")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        try {
            userRepository.deleteById(id);
            return ResponseEntity.ok("User deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error deleting user");
        }
    }

    // Get all groups
    @GetMapping("/groups")
    @PreAuthorize("hasAuthority('GROUP_ADMIN')")
    public ResponseEntity<List<Group>> getAllGroups() {
        return ResponseEntity.ok(groupRepository.findAll());
    }

    // Create group
    @PostMapping("/groups")
    @PreAuthorize("hasAuthority('GROUP_ADMIN')")
    public ResponseEntity<?> createGroup(@RequestBody CreateGroupRequest request) {
        try {
            Group group = new Group();
            group.setName(request.getName());
            group.setDescription(request.getDescription());
            group.setAccessiblePages(new HashSet<>(request.getAccessiblePages()));

            groupRepository.save(group);
            return ResponseEntity.ok("Group created successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error creating group");
        }
    }

    // Delete group
    @DeleteMapping("/groups/{id}")
    @PreAuthorize("hasAuthority('GROUP_ADMIN')")
    public ResponseEntity<?> deleteGroup(@PathVariable Long id) {
        try {
            groupRepository.deleteById(id);
            return ResponseEntity.ok("Group deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error deleting group");
        }
    }
}