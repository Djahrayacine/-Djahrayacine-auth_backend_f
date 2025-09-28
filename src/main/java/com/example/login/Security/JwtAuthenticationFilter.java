package com.example.login.Security;

import com.example.login.Util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Cookie;
import java.io.IOException;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String requestPath = request.getRequestURI();

        // Skip JWT validation for auth endpoints and OPTIONS requests
        if ("OPTIONS".equalsIgnoreCase(request.getMethod()) ||
                requestPath.startsWith("/api/auth/")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = extractToken(request);

        // Only set authentication if we have a valid token
        if (token != null && jwtUtil.validateToken(token)) {
            try {
                String username = jwtUtil.getUsernameFromToken(token);
                Set<String> groups = jwtUtil.getGroupsFromToken(token);

                Set<SimpleGrantedAuthority> authorities = groups.stream()
                        .map(SimpleGrantedAuthority::new)  // Remove "GROUP_" prefix
                        .collect(Collectors.toSet());

                UsernamePasswordAuthenticationToken auth =
                        new UsernamePasswordAuthenticationToken(username, null, authorities);
                SecurityContextHolder.getContext().setAuthentication(auth);

                System.out.println("JWT Filter - Authenticated user: " + username + " with groups: " + groups);
            } catch (Exception e) {
                System.out.println("JWT Filter - Error processing token: " + e.getMessage());
            }
        } else {
            System.out.println("JWT Filter - No valid token found for path: " + requestPath);
        }

        filterChain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest request) {
        // First try Authorization header
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            System.out.println("JWT Filter - Found Bearer token");
            return authHeader.substring(7);
        }

        // Then try cookie
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if ("token".equals(cookie.getName())) {
                    System.out.println("JWT Filter - Found token cookie");
                    return cookie.getValue();
                }
            }
        }

        return null;
    }
}