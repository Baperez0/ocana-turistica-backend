package com.ocana.turistica.controller;

import com.ocana.turistica.dto.TouristSpotDTO;
import com.ocana.turistica.exception.ResourceNotFoundException;
import com.ocana.turistica.service.CloudinaryService;
import com.ocana.turistica.service.TouristSpotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/spots")
public class TouristSpotController {

    @Autowired
    private TouristSpotService touristSpotService;

    @Autowired
    private CloudinaryService cloudinaryService;

    @GetMapping
    public ResponseEntity<Page<TouristSpotDTO>> getAllTouristSpots(
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDirection) {

        Sort sort = Sort.by(
            sortDirection.equalsIgnoreCase("ASC") ? Sort.Direction.ASC : Sort.Direction.DESC,
            sortBy
        );

        Pageable pageable = PageRequest.of(page, Math.min(Math.max(size, 1), 100), sort);
        Page<TouristSpotDTO> spots;

        if (categoryId != null) {
            spots = touristSpotService.getTouristSpotsByCategory(categoryId, pageable);
        } else {
            spots = touristSpotService.getAllTouristSpots(pageable);
        }

        return ResponseEntity.ok(spots);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TouristSpotDTO> getTouristSpotById(@PathVariable UUID id) {
        TouristSpotDTO spot = touristSpotService.getTouristSpotById(id);
        return ResponseEntity.ok(spot);
    }

    @GetMapping("/featured")
    public ResponseEntity<List<TouristSpotDTO>> getFeaturedSpots() {
        List<TouristSpotDTO> spots = touristSpotService.getFeaturedSpots();
        return ResponseEntity.ok(spots);
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<Page<TouristSpotDTO>> getTouristSpotsByCategory(
            @PathVariable UUID categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, Math.min(Math.max(size, 1), 100), Sort.by("createdAt").descending());
        Page<TouristSpotDTO> spots = touristSpotService.getTouristSpotsByCategory(categoryId, pageable);

        return ResponseEntity.ok(spots);
    }

    @GetMapping("/search")
    public ResponseEntity<Page<TouristSpotDTO>> searchTouristSpots(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, Math.min(Math.max(size, 1), 100), Sort.by("name").ascending());
        Page<TouristSpotDTO> spots = touristSpotService.searchTouristSpots(q, pageable);

        return ResponseEntity.ok(spots);
    }

    @GetMapping("/nearby")
    public ResponseEntity<List<TouristSpotDTO>> getNearbySpots(
            @RequestParam Double lat,
            @RequestParam Double lng,
            @RequestParam(defaultValue = "5.0") Double radius) {

        List<TouristSpotDTO> spots = touristSpotService.getNearbySpots(lat, lng, radius);
        return ResponseEntity.ok(spots);
    }

    /**
     * Sube una imagen para un sitio turístico
     * Solo usuarios autenticados pueden subir imágenes
     */
    @PostMapping("/{id}/images")
    @PreAuthorize("hasAnyRole('ADMIN','BUSINESS_OWNER')")
    public ResponseEntity<Map<String, Object>> uploadSpotImage(
            @PathVariable UUID id,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal(errorOnInvalidType = false) UserDetails userDetails) {

        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        try {
            // Validar que el sitio existe
            TouristSpotDTO spot = touristSpotService.getTouristSpotById(id);

            // Validar tamaño del archivo (max 10MB)
            if (file.getSize() > 10 * 1024 * 1024) {
                Map<String, Object> error = new HashMap<>();
                error.put("error", "El archivo no debe superar 10MB");
                return ResponseEntity.badRequest().body(error);
            }

            // Subir imagen a Cloudinary en la carpeta "spots"
            String imageUrl = cloudinaryService.uploadImage(file, "spots");

            // Agregar imagen al sitio turístico
            TouristSpotDTO updatedSpot = touristSpotService.addImageToSpot(id, imageUrl);

            // Retornar respuesta
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Imagen subida correctamente");
            response.put("imageUrl", imageUrl);
            response.put("spot", updatedSpot);

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Error al subir la imagen: " + e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    /**
     * Elimina una imagen de un sitio turístico
     * Solo usuarios autenticados pueden eliminar imágenes
     */
    @DeleteMapping("/{id}/images")
    @PreAuthorize("hasAnyRole('ADMIN','BUSINESS_OWNER')")
    public ResponseEntity<Map<String, Object>> deleteSpotImage(
            @PathVariable UUID id,
            @RequestParam("imageUrl") String imageUrl,
            @AuthenticationPrincipal(errorOnInvalidType = false) UserDetails userDetails) {

        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        try {
            // Eliminar imagen del sitio turístico
            TouristSpotDTO updatedSpot = touristSpotService.removeImageFromSpot(id, imageUrl);

            // Eliminar de Cloudinary
            cloudinaryService.deleteImage(imageUrl);

            // Retornar respuesta
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Imagen eliminada correctamente");
            response.put("spot", updatedSpot);

            return ResponseEntity.ok(response);

        } catch (ResourceNotFoundException e) {
            throw e; // que GlobalExceptionHandler responda 404 y no 500
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Error al eliminar la imagen: " + e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }
}
