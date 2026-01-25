package com.ocana.turistica.controller;

import com.ocana.turistica.dto.VisitedPlaceDTO;
import com.ocana.turistica.service.VisitedPlaceService;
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
public class VisitedPlaceController {

    @Autowired
    private VisitedPlaceService visitedPlaceService;

    // Get all visited places
    @GetMapping("/visited")
    public ResponseEntity<List<VisitedPlaceDTO>> getUserVisitedPlaces(
            @AuthenticationPrincipal UserDetails userDetails) {

        List<VisitedPlaceDTO> visitedPlaces = visitedPlaceService.getUserVisitedPlaces(userDetails.getUsername());
        return ResponseEntity.ok(visitedPlaces);
    }

    // Mark spot as visited
    @PostMapping("/spots/{spotId}/visited")
    public ResponseEntity<VisitedPlaceDTO> markSpotAsVisited(
            @PathVariable UUID spotId,
            @RequestBody(required = false) Map<String, String> body,
            @AuthenticationPrincipal UserDetails userDetails) {

        String notes = body != null ? body.get("notes") : null;
        VisitedPlaceDTO visitedPlace = visitedPlaceService.markSpotAsVisited(userDetails.getUsername(), spotId, notes);
        return ResponseEntity.status(HttpStatus.CREATED).body(visitedPlace);
    }

    // Mark hotel as visited
    @PostMapping("/hotels/{hotelId}/visited")
    public ResponseEntity<VisitedPlaceDTO> markHotelAsVisited(
            @PathVariable UUID hotelId,
            @RequestBody(required = false) Map<String, String> body,
            @AuthenticationPrincipal UserDetails userDetails) {

        String notes = body != null ? body.get("notes") : null;
        VisitedPlaceDTO visitedPlace = visitedPlaceService.markHotelAsVisited(userDetails.getUsername(), hotelId, notes);
        return ResponseEntity.status(HttpStatus.CREATED).body(visitedPlace);
    }

    // Mark restaurant as visited
    @PostMapping("/restaurants/{restaurantId}/visited")
    public ResponseEntity<VisitedPlaceDTO> markRestaurantAsVisited(
            @PathVariable UUID restaurantId,
            @RequestBody(required = false) Map<String, String> body,
            @AuthenticationPrincipal UserDetails userDetails) {

        String notes = body != null ? body.get("notes") : null;
        VisitedPlaceDTO visitedPlace = visitedPlaceService.markRestaurantAsVisited(userDetails.getUsername(), restaurantId, notes);
        return ResponseEntity.status(HttpStatus.CREATED).body(visitedPlace);
    }
}
