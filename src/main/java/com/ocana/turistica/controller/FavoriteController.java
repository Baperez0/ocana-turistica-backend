package com.ocana.turistica.controller;

import com.ocana.turistica.dto.FavoriteDTO;
import com.ocana.turistica.model.enums.FavoritableType;
import com.ocana.turistica.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    // Get all favorites
    @GetMapping("/favorites")
    public ResponseEntity<List<FavoriteDTO>> getUserFavorites(
            @RequestParam(required = false) String type,
            @AuthenticationPrincipal(errorOnInvalidType = false) UserDetails userDetails) {

        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        List<FavoriteDTO> favorites;
        if (type != null && !type.isEmpty()) {
            FavoritableType favoritableType = FavoritableType.valueOf(type.toUpperCase());
            favorites = favoriteService.getUserFavoritesByType(userDetails.getUsername(), favoritableType);
        } else {
            favorites = favoriteService.getUserFavorites(userDetails.getUsername());
        }

        return ResponseEntity.ok(favorites);
    }

    // Spot Favorites
    @PostMapping("/spots/{spotId}/favorite")
    public ResponseEntity<FavoriteDTO> addSpotToFavorites(
            @PathVariable UUID spotId,
            @AuthenticationPrincipal(errorOnInvalidType = false) UserDetails userDetails) {

        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        FavoriteDTO favorite = favoriteService.addFavoriteSpot(userDetails.getUsername(), spotId);
        return ResponseEntity.status(HttpStatus.CREATED).body(favorite);
    }

    @DeleteMapping("/spots/{spotId}/favorite")
    public ResponseEntity<Map<String, String>> removeSpotFromFavorites(
            @PathVariable UUID spotId,
            @AuthenticationPrincipal(errorOnInvalidType = false) UserDetails userDetails) {

        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Map<String, String> response = favoriteService.removeFavoriteSpot(userDetails.getUsername(), spotId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/spots/{spotId}/favorite")
    public ResponseEntity<Map<String, Boolean>> isSpotFavorite(
            @PathVariable UUID spotId,
            @AuthenticationPrincipal(errorOnInvalidType = false) UserDetails userDetails) {

        // Debug logs
        System.out.println("=== isSpotFavorite Controller Debug ===");
        System.out.println("SpotId: " + spotId);
        System.out.println("UserDetails: " + userDetails);
        System.out.println("UserDetails is null: " + (userDetails == null));
        if (userDetails != null) {
            System.out.println("Username: " + userDetails.getUsername());
        }
        System.out.println("=======================================");

        // Si no hay usuario autenticado, devolver false en lugar de 401
        if (userDetails == null) {
            System.out.println("UserDetails is null, returning false");
            return ResponseEntity.ok(Map.of("isFavorite", false));
        }

        boolean isFavorite = favoriteService.isFavorite(userDetails.getUsername(), FavoritableType.SPOT, spotId);
        return ResponseEntity.ok(Map.of("isFavorite", isFavorite));
    }

    // Hotel Favorites
    @PostMapping("/hotels/{hotelId}/favorite")
    public ResponseEntity<FavoriteDTO> addHotelToFavorites(
            @PathVariable UUID hotelId,
            @AuthenticationPrincipal(errorOnInvalidType = false) UserDetails userDetails) {

        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        FavoriteDTO favorite = favoriteService.addFavoriteHotel(userDetails.getUsername(), hotelId);
        return ResponseEntity.status(HttpStatus.CREATED).body(favorite);
    }

    @DeleteMapping("/hotels/{hotelId}/favorite")
    public ResponseEntity<Map<String, String>> removeHotelFromFavorites(
            @PathVariable UUID hotelId,
            @AuthenticationPrincipal(errorOnInvalidType = false) UserDetails userDetails) {

        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Map<String, String> response = favoriteService.removeFavoriteHotel(userDetails.getUsername(), hotelId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/hotels/{hotelId}/favorite")
    public ResponseEntity<Map<String, Boolean>> isHotelFavorite(
            @PathVariable UUID hotelId,
            @AuthenticationPrincipal(errorOnInvalidType = false) UserDetails userDetails) {

        // Si no hay usuario autenticado, devolver false en lugar de 401
        if (userDetails == null) {
            return ResponseEntity.ok(Map.of("isFavorite", false));
        }

        boolean isFavorite = favoriteService.isFavorite(userDetails.getUsername(), FavoritableType.HOTEL, hotelId);
        return ResponseEntity.ok(Map.of("isFavorite", isFavorite));
    }

    // Restaurant Favorites
    @PostMapping("/restaurants/{restaurantId}/favorite")
    public ResponseEntity<FavoriteDTO> addRestaurantToFavorites(
            @PathVariable UUID restaurantId,
            @AuthenticationPrincipal(errorOnInvalidType = false) UserDetails userDetails) {

        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        FavoriteDTO favorite = favoriteService.addFavoriteRestaurant(userDetails.getUsername(), restaurantId);
        return ResponseEntity.status(HttpStatus.CREATED).body(favorite);
    }

    @DeleteMapping("/restaurants/{restaurantId}/favorite")
    public ResponseEntity<Map<String, String>> removeRestaurantFromFavorites(
            @PathVariable UUID restaurantId,
            @AuthenticationPrincipal(errorOnInvalidType = false) UserDetails userDetails) {

        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Map<String, String> response = favoriteService.removeFavoriteRestaurant(userDetails.getUsername(), restaurantId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/restaurants/{restaurantId}/favorite")
    public ResponseEntity<Map<String, Boolean>> isRestaurantFavorite(
            @PathVariable UUID restaurantId,
            @AuthenticationPrincipal(errorOnInvalidType = false) UserDetails userDetails) {

        // Si no hay usuario autenticado, devolver false en lugar de 401
        if (userDetails == null) {
            return ResponseEntity.ok(Map.of("isFavorite", false));
        }

        boolean isFavorite = favoriteService.isFavorite(userDetails.getUsername(), FavoritableType.RESTAURANT, restaurantId);
        return ResponseEntity.ok(Map.of("isFavorite", isFavorite));
    }
}
