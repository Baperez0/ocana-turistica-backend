package com.ocana.turistica.controller;

import com.ocana.turistica.dto.FavoriteDTO;
import com.ocana.turistica.dto.ReviewDTO;
import com.ocana.turistica.dto.UserDTO;
import com.ocana.turistica.dto.request.UpdateAvatarRequest;
import com.ocana.turistica.dto.request.UpdatePasswordRequest;
import com.ocana.turistica.dto.request.UpdateUserRequest;
import com.ocana.turistica.service.CloudinaryService;
import com.ocana.turistica.service.FavoriteService;
import com.ocana.turistica.service.LocalStorageService;
import com.ocana.turistica.service.ReviewService;
import com.ocana.turistica.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private FavoriteService favoriteService;

    @Autowired
    private ReviewService reviewService;

    @Autowired
    private CloudinaryService cloudinaryService;

    @Autowired
    private LocalStorageService localStorageService;

    @GetMapping("/me/favorites")
    public ResponseEntity<List<FavoriteDTO>> getUserFavorites(
            @AuthenticationPrincipal(errorOnInvalidType = false) UserDetails userDetails) {
        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        List<FavoriteDTO> favorites = favoriteService.getUserFavorites(userDetails.getUsername());
        return ResponseEntity.ok(favorites);
    }

    @GetMapping("/me/reviews")
    public ResponseEntity<List<ReviewDTO>> getUserReviews(
            @AuthenticationPrincipal(errorOnInvalidType = false) UserDetails userDetails) {
        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        List<ReviewDTO> reviews = reviewService.getUserReviews(userDetails.getUsername());
        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/me/stats")
    public ResponseEntity<Map<String, Integer>> getUserStats(
            @AuthenticationPrincipal(errorOnInvalidType = false) UserDetails userDetails) {
        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        Map<String, Integer> stats = new HashMap<>();
        stats.put("favorites", favoriteService.getUserFavoritesCount(userDetails.getUsername()));
        stats.put("reviews", reviewService.getUserReviewsCount(userDetails.getUsername()));
        stats.put("visited", 0);
        return ResponseEntity.ok(stats);
    }

    @PutMapping("/me")
    public ResponseEntity<UserDTO> updateProfile(
            @Valid @RequestBody UpdateUserRequest request,
            @AuthenticationPrincipal(errorOnInvalidType = false) UserDetails userDetails) {
        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        UserDTO user = userService.updateUser(userDetails.getUsername(), request);
        return ResponseEntity.ok(user);
    }

    @PutMapping("/me/avatar")
    public ResponseEntity<UserDTO> updateAvatar(
            @Valid @RequestBody UpdateAvatarRequest request,
            @AuthenticationPrincipal(errorOnInvalidType = false) UserDetails userDetails) {
        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        UserDTO user = userService.updateAvatar(userDetails.getUsername(), request.getAvatarUrl());
        return ResponseEntity.ok(user);
    }

    @PostMapping("/me/avatar/upload")
    public ResponseEntity<?> uploadAvatar(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Validar tamaño del archivo (max 5MB para avatares)
            if (file.getSize() > 5 * 1024 * 1024) {
                response.put("error", "El avatar no debe superar 5MB");
                return ResponseEntity.badRequest().body(response);
            }

            String avatarUrl;

            // Intentar subir a Cloudinary primero
            try {
                System.out.println("🔄 Intentando subir avatar a Cloudinary...");
                avatarUrl = cloudinaryService.uploadImage(file, "avatars");
                System.out.println("✅ Avatar subido a Cloudinary exitosamente: " + avatarUrl);
            } catch (Exception cloudinaryError) {
                System.out.println("❌ Error en Cloudinary: " + cloudinaryError.getMessage());
                System.out.println("🔄 Usando almacenamiento local como respaldo...");
                
                // Si Cloudinary falla, usar almacenamiento local
                avatarUrl = localStorageService.uploadImage(file, "avatars");
                System.out.println("✅ Avatar guardado localmente: " + avatarUrl);
            }

            // Actualizar avatar del usuario
            UserDTO user = userService.updateAvatar(userDetails.getUsername(), avatarUrl);
            System.out.println("✅ Avatar actualizado en base de datos para usuario: " + userDetails.getUsername());

            return ResponseEntity.ok(user);

        } catch (Exception e) {
            System.out.println("💥 Error general al subir avatar: " + e.getMessage());
            e.printStackTrace();
            
            response.put("error", "Error al subir avatar: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PutMapping("/me/password")
    public ResponseEntity<Map<String, String>> updatePassword(
            @Valid @RequestBody UpdatePasswordRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        Map<String, String> response = userService.updatePassword(userDetails.getUsername(), request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/me")
    public ResponseEntity<Map<String, String>> deleteAccount(
            @AuthenticationPrincipal UserDetails userDetails) {
        Map<String, String> response = userService.deleteAccount(userDetails.getUsername());
        return ResponseEntity.ok(response);
    }
}