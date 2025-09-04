package com.example.demo;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
public class DemoController {

    @GetMapping("/hello")
    public String hello() {
        return "Hello, Spring Boot with HTTP/3!";
    }

    @GetMapping("/api/hello")
    public String apiHello() {
        return "Hello from API endpoint with HTTP/3!";
    }

    @GetMapping("/api/protected/user")
    public Map<String, Object> protectedUser(Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Hello from protected endpoint!");
        response.put("timestamp", LocalDateTime.now());
        response.put("protocol", "HTTP/3");
        
        if (authentication != null) {
            response.put("authenticated", true);
            response.put("principal", authentication.getName());
            response.put("authorities", authentication.getAuthorities());
            
            if (authentication.getPrincipal() instanceof Jwt jwt) {
                response.put("subject", jwt.getSubject());
                response.put("scopes", jwt.getClaimAsStringList("scope"));
                response.put("clientId", jwt.getClaimAsString("client_id"));
            }
        } else {
            response.put("authenticated", false);
        }
        
        return response;
    }

    @GetMapping("/api/protected/admin")
    public Map<String, Object> protectedAdmin(Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Hello from admin endpoint!");
        response.put("timestamp", LocalDateTime.now());
        response.put("protocol", "HTTP/3");
        response.put("level", "ADMIN");
        
        if (authentication != null) {
            response.put("authenticated", true);
            response.put("principal", authentication.getName());
            response.put("authorities", authentication.getAuthorities());
        }
        
        return response;
    }

    @PostMapping("/api/protected/data")
    public Map<String, Object> postProtectedData(@RequestBody Map<String, Object> data, Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Data received successfully!");
        response.put("timestamp", LocalDateTime.now());
        response.put("protocol", "HTTP/3");
        response.put("receivedData", data);
        
        if (authentication != null) {
            response.put("processedBy", authentication.getName());
        }
        
        return response;
    }

    @GetMapping("/public/info")
    public Map<String, Object> publicInfo() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "This is a public endpoint");
        response.put("timestamp", LocalDateTime.now());
        response.put("protocol", "HTTP/3");
        response.put("authRequired", false);
        response.put("endpoints", Map.of(
            "public", "/hello, /public/info",
            "protected", "/api/protected/user, /api/protected/admin, /api/protected/data",
            "oauth2", "/oauth2/authorize, /oauth2/token"
        ));
        
        return response;
    }
}