package com.ocana.turistica.controller;

import com.ocana.turistica.dto.ReviewDTO;
import com.ocana.turistica.dto.request.CreateReviewRequest;
import com.ocana.turistica.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @GetMapping("/spots/{spotId}/reviews")
    public ResponseEntity<Page<ReviewDTO>> getSpotReviews(
            @PathVariable UUID spotId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, Math.min(Math.max(size, 1), 100), Sort.by("createdAt").descending());
        Page<ReviewDTO> reviews = reviewService.getReviewsBySpot(spotId, pageable);

        return ResponseEntity.ok(reviews);
    }

    @PostMapping("/spots/{spotId}/reviews")
    public ResponseEntity<ReviewDTO> createSpotReview(
            @PathVariable UUID spotId,
            @Valid @RequestBody CreateReviewRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        ReviewDTO createdReview = reviewService.createReviewForSpot(
            spotId,
            userDetails.getUsername(),
            request
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(createdReview);
    }

    @GetMapping("/hotels/{hotelId}/reviews")
    public ResponseEntity<Page<ReviewDTO>> getHotelReviews(
            @PathVariable UUID hotelId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, Math.min(Math.max(size, 1), 100), Sort.by("createdAt").descending());
        Page<ReviewDTO> reviews = reviewService.getReviewsByHotel(hotelId, pageable);

        return ResponseEntity.ok(reviews);
    }

    @PostMapping("/hotels/{hotelId}/reviews")
    public ResponseEntity<ReviewDTO> createHotelReview(
            @PathVariable UUID hotelId,
            @Valid @RequestBody CreateReviewRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        ReviewDTO createdReview = reviewService.createReviewForHotel(
            hotelId,
            userDetails.getUsername(),
            request
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(createdReview);
    }

    @GetMapping("/restaurants/{restaurantId}/reviews")
    public ResponseEntity<Page<ReviewDTO>> getRestaurantReviews(
            @PathVariable UUID restaurantId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, Math.min(Math.max(size, 1), 100), Sort.by("createdAt").descending());
        Page<ReviewDTO> reviews = reviewService.getReviewsByRestaurant(restaurantId, pageable);

        return ResponseEntity.ok(reviews);
    }

    @PostMapping("/restaurants/{restaurantId}/reviews")
    public ResponseEntity<ReviewDTO> createRestaurantReview(
            @PathVariable UUID restaurantId,
            @Valid @RequestBody CreateReviewRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        ReviewDTO createdReview = reviewService.createReviewForRestaurant(
            restaurantId,
            userDetails.getUsername(),
            request
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(createdReview);
    }

    @DeleteMapping("/reviews/{reviewId}")
    public ResponseEntity<Map<String, String>> deleteReview(
            @PathVariable UUID reviewId,
            @AuthenticationPrincipal UserDetails userDetails) {

        Map<String, String> response = reviewService.deleteReview(userDetails.getUsername(), reviewId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/reviews/{reviewId}")
    public ResponseEntity<ReviewDTO> updateReview(
            @PathVariable UUID reviewId,
            @Valid @RequestBody CreateReviewRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        ReviewDTO updatedReview = reviewService.updateReview(
            reviewId,
            userDetails.getUsername(),
            request
        );

        return ResponseEntity.ok(updatedReview);
    }
}