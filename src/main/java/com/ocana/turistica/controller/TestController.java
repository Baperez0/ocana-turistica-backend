package com.ocana.turistica.controller;

import com.cloudinary.Cloudinary;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/test")
public class TestController {

    @Autowired
    private Cloudinary cloudinary;

    @Value("${cloudinary.cloud-name}")
    private String cloudName;

    @Value("${cloudinary.api-key}")
    private String apiKey;

    @GetMapping("/cloudinary")
    @PreAuthorize("permitAll()")
    public ResponseEntity<Map<String, Object>> testCloudinary() {
        Map<String, Object> response = new HashMap<>();

        try {
            // Verificar configuración
            response.put("cloudName", cloudName);
            response.put("apiKeyExists", apiKey != null && !apiKey.isEmpty());
            response.put("cloudinaryInitialized", cloudinary != null);

            // Intentar obtener la configuración del bean
            if (cloudinary != null) {
                Map config = cloudinary.config.asMap();
                response.put("cloudinaryConfig", Map.of(
                        "cloudName", config.get("cloud_name"),
                        "apiKeyConfigured", config.get("api_key") != null,
                        "secure", config.get("secure")
                ));
            }

            response.put("status", "success");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("status", "error");
            response.put("error", e.getMessage());
            response.put("errorType", e.getClass().getSimpleName());
            return ResponseEntity.internalServerError().body(response);
        }
    }
}
