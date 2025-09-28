package com.example.login.Controllers;

import com.example.login.Dto.LoginRequest;
import com.example.login.Dto.JwtResponse;
import com.example.login.Models.User;
import com.example.login.Repositories.UserRepository;
import com.example.login.Security.CustomUserDetails;
import com.example.login.Util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepository;

    private boolean isProd() {
        return false;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest, HttpServletResponse response) {
        try {
            // DEBUG: Print login attempt details
            System.out.println("Attempting login for user: " + loginRequest.getUsername());
            System.out.println("Password from request: " + loginRequest.getPassword());

            // Check what's in DB
            User dbUser = userRepository.findByUsername(loginRequest.getUsername()).orElse(null);
            if (dbUser != null) {
                System.out.println("DB password: " + dbUser.getPassword());
            } else {
                System.out.println("User not found in database");
            }

            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    )
            );

            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            String token = jwtUtil.generateToken(
                    userDetails.getUsername(),
                    userDetails.getGroupNames(),
                    userDetails.getAccessiblePages()
            );

            // FIXED: Set httpOnly to false so JavaScript can read the token cookie
            ResponseCookie tokenCookie = ResponseCookie.from("token", token)
                    .httpOnly(false)  // CHANGED FROM true TO false
                    .secure(isProd())
                    .sameSite(isProd() ? "None" : "Lax")
                    .domain("localhost")
                    .path("/")
                    .maxAge(8 * 60 * 60)
                    .build();

            String pagesValue = String.join(",", userDetails.getAccessiblePages());
            String encodedPagesValue = URLEncoder.encode(pagesValue, StandardCharsets.UTF_8);

            ResponseCookie pagesCookie = ResponseCookie.from("accessiblePages", encodedPagesValue)
                    .httpOnly(false)
                    .secure(isProd())
                    .sameSite(isProd() ? "None" : "Lax")
                    .domain("localhost")
                    .path("/")
                    .maxAge(8 * 60 * 60)
                    .build();

            response.addHeader("Set-Cookie", tokenCookie.toString());
            response.addHeader("Set-Cookie", pagesCookie.toString());

            JwtResponse body = new JwtResponse(
                    token,
                    userDetails.getUsername(),
                    userDetails.getGroupNames(),
                    userDetails.getAccessiblePages()
            );

            return ResponseEntity.ok().body(body);

        } catch (Exception e) {
            System.out.println("Authentication failed: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Invalid credentials");
        }
    }

    @GetMapping("/validate")
    public ResponseEntity<?> validateToken(@CookieValue(value = "token", required = false) String token) {
        if (token == null || token.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("valid", false, "reason", "No token cookie"));
        }
        boolean valid = jwtUtil.validateToken(token);
        if (valid) {
            return ResponseEntity.ok(Map.of("valid", true));
        } else {
            return ResponseEntity.badRequest().body(Map.of("valid", false, "reason", "Invalid token"));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletResponse response) {
        ResponseCookie clearToken = ResponseCookie.from("token", "")
                .httpOnly(false)  // CHANGED FROM true TO false
                .secure(isProd())
                .sameSite(isProd() ? "None" : "Lax")
                .domain("localhost")
                .path("/")
                .maxAge(0)
                .build();

        ResponseCookie clearPages = ResponseCookie.from("accessiblePages", "")
                .httpOnly(false)
                .secure(isProd())
                .sameSite(isProd() ? "None" : "Lax")
                .domain("localhost")
                .path("/")
                .maxAge(0)
                .build();

        response.addHeader("Set-Cookie", clearToken.toString());
        response.addHeader("Set-Cookie", clearPages.toString());

        return ResponseEntity.ok().body(Map.of("ok", true));
    }
}