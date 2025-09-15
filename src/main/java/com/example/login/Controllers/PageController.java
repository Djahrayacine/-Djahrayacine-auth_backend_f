package com.example.login.Controllers;

import com.example.login.Util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Set;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class PageController {

    @Autowired
    private JwtUtil jwtUtil;

    private boolean hasPageAccess(HttpServletRequest request, String page) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            Set<String> accessiblePages = jwtUtil.getAccessiblePagesFromToken(token);
            return accessiblePages.contains(page);
        }
        return false;
    }

    @GetMapping("/admin/dashboard")
    @PreAuthorize("hasAuthority('GROUP_ADMIN')")
    public ResponseEntity<?> adminDashboard(HttpServletRequest request) {
        if (!hasPageAccess(request, "admin_dashboard")) {
            return ResponseEntity.status(403).body("Access denied to this page");
        }
        return ResponseEntity.ok("Welcome to Admin Dashboard");
    }

    @GetMapping("/user/profile")
    @PreAuthorize("hasAnyAuthority('GROUP_USER', 'GROUP_ADMIN')")
    public ResponseEntity<?> userProfile(HttpServletRequest request) {
        if (!hasPageAccess(request, "user_profile")) {
            return ResponseEntity.status(403).body("Access denied to this page");
        }
        return ResponseEntity.ok("Welcome to User Profile");
    }

    @GetMapping("/manager/reports")
    @PreAuthorize("hasAuthority('GROUP_MANAGER')")
    public ResponseEntity<?> managerReports(HttpServletRequest request) {
        if (!hasPageAccess(request, "manager_reports")) {
            return ResponseEntity.status(403).body("Access denied to this page");
        }
        return ResponseEntity.ok("Welcome to Manager Reports");
    }

    @GetMapping("/common/home")
    public ResponseEntity<?> commonHome(HttpServletRequest request) {
        if (!hasPageAccess(request, "common_home")) {
            return ResponseEntity.status(403).body("Access denied to this page");
        }
        return ResponseEntity.ok("Welcome to Common Home Page");
    }
}