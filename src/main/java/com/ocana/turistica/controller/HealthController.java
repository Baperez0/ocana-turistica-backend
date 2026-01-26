package com.ocana.turistica.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
public class HealthController {
    
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "ocana-turistica-backend");
        response.put("message", "Ocana Turistica API is running");
        response.put("timestamp", LocalDateTime.now());
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/ping")
    public ResponseEntity<Map<String, String>> ping() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "pong");
        response.put("timestamp", LocalDateTime.now().toString());
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> status() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "RUNNING");
        response.put("service", "ocana-turistica-backend");
        response.put("environment", "production");
        response.put("timestamp", LocalDateTime.now());
        
        Map<String, String> runtime = new HashMap<>();
        runtime.put("java_version", System.getProperty("java.version"));
        runtime.put("os", System.getProperty("os.name"));
        response.put("runtime", runtime);
        
        return ResponseEntity.ok(response);
    }
}
