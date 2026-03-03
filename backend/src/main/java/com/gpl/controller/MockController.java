package com.gpl.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/mock")
@Slf4j
public class MockController {

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String username = body.getOrDefault("username", "");
        String password = body.getOrDefault("password", "");

        if ("admin".equals(username) && "admin".equals(password)) {
            log.info("Mock login succeeded for user: {}", username);
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Login successful"
            ));
        }

        log.warn("Mock login failed for user: {}", username);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                "status", "failure",
                "message", "Invalid credentials"
        ));
    }

    @GetMapping("/error")
    public ResponseEntity<Map<String, Object>> simulateError() {
        log.error("Simulated internal server error");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "status", "error",
                "message", "Internal server error"
        ));
    }
}
