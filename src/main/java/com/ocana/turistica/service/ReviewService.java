package com.ocana.turistica.service;

import com.ocana.turistica.dto.ReviewDTO;
import com.ocana.turistica.dto.UserDTO;
import com.ocana.turistica.dto.request.CreateReviewRequest;
import com.ocana.turistica.exception.BadRequestException;
import com.ocana.turistica.exception.ResourceNotFoundException;
import com.ocana.turistica.model.*;
import com.ocana.turistica.model.enums.ReviewableType;
import com.ocana.turistica.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private TouristSpotRepository touristSpotRepository;

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuthService authService;

    @Transactional(readOnly = true)
    public Page<ReviewDTO> getReviewsBySpot(UUID spotId, Pageable pageable) {
        return getReviewsByReviewable(ReviewableType.SPOT, spotId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<ReviewDTO> getReviewsByHotel(UUID hotelId, Pageable pageable) {
        return getReviewsByReviewable(ReviewableType.HOTEL, hotelId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<ReviewDTO> getReviewsByRestaurant(UUID restaurantId, Pageable pageable) {
        return getReviewsByReviewable(ReviewableType.RESTAURANT, restaurantId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<ReviewDTO> getReviewsByUser(UUID userId, Pageable pageable) {
        Page<Review> reviews = reviewRepository.findByUserId(userId, pageable);
        return reviews.map(this::convertToDTO);
    }

    private Page<ReviewDTO> getReviewsByReviewable(ReviewableType type, UUID id, Pageable pageable) {
        Page<Review> reviews = reviewRepository.findByReviewableTypeAndReviewableId(type, id, pageable);
        return reviews.map(this::convertToDTO);
    }

    @Transactional
    public ReviewDTO createReviewForSpot(UUID spotId, String userEmail, CreateReviewRequest request) {
        if (!touristSpotRepository.existsById(spotId)) {
            throw new ResourceNotFoundException("TouristSpot", "id", spotId);
        }

        Review review = createReview(ReviewableType.SPOT, spotId, userEmail, request);
        updateSpotRating(spotId);
        return convertToDTO(review);
    }

    @Transactional
    public ReviewDTO createReviewForHotel(UUID hotelId, String userEmail, CreateReviewRequest request) {
        if (!hotelRepository.existsById(hotelId)) {
            throw new ResourceNotFoundException("Hotel", "id", hotelId);
        }

        Review review = createReview(ReviewableType.HOTEL, hotelId, userEmail, request);
        updateHotelRating(hotelId);
        return convertToDTO(review);
    }

    @Transactional
    public ReviewDTO createReviewForRestaurant(UUID restaurantId, String userEmail, CreateReviewRequest request) {
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new ResourceNotFoundException("Restaurant", "id", restaurantId);
        }

        Review review = createReview(ReviewableType.RESTAURANT, restaurantId, userEmail, request);
        updateRestaurantRating(restaurantId);
        return convertToDTO(review);
    }

    @Transactional
public Map<String, String> deleteReview(String userEmail, UUID reviewId) {
    Review review = reviewRepository.findById(reviewId)
        .orElseThrow(() -> new ResourceNotFoundException("Review", "id", reviewId));
    
    User user = userRepository.findByEmail(userEmail)
        .orElseThrow(() -> new ResourceNotFoundException("User", "email", userEmail));
    
    if (!review.getUser().getId().equals(user.getId())) {
        throw new BadRequestException("You can only delete your own reviews");
    }
    
    ReviewableType type = review.getReviewableType();
    UUID reviewableId = review.getReviewableId();
    
    reviewRepository.delete(review);
    
    if (type == ReviewableType.SPOT) {
        updateSpotRating(reviewableId);
    } else if (type == ReviewableType.HOTEL) {
        updateHotelRating(reviewableId);
    } else if (type == ReviewableType.RESTAURANT) {
        updateRestaurantRating(reviewableId);
    }
    
    Map<String, String> response = new HashMap<>();
    response.put("message", "Review deleted successfully");
    return response;
}

    private Review createReview(ReviewableType type, UUID reviewableId, String userEmail, CreateReviewRequest request) {
        User user = userRepository.findByEmail(userEmail)
            .orElseThrow(() -> new ResourceNotFoundException("User", "email", userEmail));

        if (reviewRepository.existsByUserIdAndReviewableTypeAndReviewableId(user.getId(), type, reviewableId)) {
            throw new BadRequestException("You have already reviewed this item");
        }

        Review review = new Review();
        review.setUser(user);
        review.setReviewableType(type);
        review.setReviewableId(reviewableId);
        review.setRating(request.getRating());
        review.setComment(request.getComment());
        review.setImages(request.getImages());
        review.setIsVerified(false);
        review.setHelpfulCount(0);

        return reviewRepository.save(review);
    }

    private void updateSpotRating(UUID spotId) {
        TouristSpot spot = touristSpotRepository.findWithLockById(spotId).orElse(null);
        if (spot != null) {
            BigDecimal avgRating = reviewRepository.calculateAverageRating(ReviewableType.SPOT, spotId);
            Integer count = reviewRepository.countByReviewableTypeAndReviewableId(ReviewableType.SPOT, spotId);
            spot.setAvgRating(avgRating != null ? avgRating : BigDecimal.ZERO);
            spot.setReviewCount(count != null ? count : 0);
            touristSpotRepository.save(spot);
        }
    }

    private void updateHotelRating(UUID hotelId) {
        Hotel hotel = hotelRepository.findWithLockById(hotelId).orElse(null);
        if (hotel != null) {
            BigDecimal avgRating = reviewRepository.calculateAverageRating(ReviewableType.HOTEL, hotelId);
            Integer count = reviewRepository.countByReviewableTypeAndReviewableId(ReviewableType.HOTEL, hotelId);
            hotel.setAvgRating(avgRating != null ? avgRating : BigDecimal.ZERO);
            hotel.setReviewCount(count != null ? count : 0);
            hotelRepository.save(hotel);
        }
    }

    private void updateRestaurantRating(UUID restaurantId) {
        Restaurant restaurant = restaurantRepository.findWithLockById(restaurantId).orElse(null);
        if (restaurant != null) {
            BigDecimal avgRating = reviewRepository.calculateAverageRating(ReviewableType.RESTAURANT, restaurantId);
            Integer count = reviewRepository.countByReviewableTypeAndReviewableId(ReviewableType.RESTAURANT, restaurantId);
            restaurant.setAvgRating(avgRating != null ? avgRating : BigDecimal.ZERO);
            restaurant.setReviewCount(count != null ? count : 0);
            restaurantRepository.save(restaurant);
        }
    }

    private ReviewDTO convertToDTO(Review review) {
        return convertToDTO(review, false);
    }

    private ReviewDTO convertToDTO(Review review, boolean includeReviewableInfo) {
        ReviewDTO dto = new ReviewDTO();
        dto.setId(review.getId());
        dto.setReviewableType(review.getReviewableType().name());
        dto.setReviewableId(review.getReviewableId());
        dto.setRating(review.getRating());
        dto.setComment(review.getComment());
        dto.setImages(review.getImages());
        dto.setIsVerified(review.getIsVerified());
        dto.setHelpfulCount(review.getHelpfulCount());
        dto.setCreatedAt(review.getCreatedAt());

        if (review.getUser() != null) {
            UserDTO userDTO = new UserDTO();
            userDTO.setId(review.getUser().getId());
            userDTO.setName(review.getUser().getName());
            userDTO.setAvatarUrl(review.getUser().getAvatarUrl());
            userDTO.setIsVerified(review.getUser().getIsVerified());
            dto.setUser(userDTO);
        }

        // Incluir información del lugar si se solicita
        if (includeReviewableInfo) {
            UUID reviewableId = review.getReviewableId();
            ReviewableType type = review.getReviewableType();

            if (type == ReviewableType.SPOT) {
                touristSpotRepository.findById(reviewableId).ifPresent(spot -> {
                    Map<String, Object> spotInfo = new HashMap<>();
                    spotInfo.put("id", spot.getId());
                    spotInfo.put("name", spot.getName());
                    // Obtener la primera imagen si existe
                    if (spot.getImages() != null && !spot.getImages().isEmpty()) {
                        spotInfo.put("imageUrl", spot.getImages().get(0).getImageUrl());
                    }
                    dto.setTouristSpot(spotInfo);
                });
            } else if (type == ReviewableType.HOTEL) {
                hotelRepository.findById(reviewableId).ifPresent(hotel -> {
                    Map<String, Object> hotelInfo = new HashMap<>();
                    hotelInfo.put("id", hotel.getId());
                    hotelInfo.put("name", hotel.getName());
                    if (hotel.getImages() != null && !hotel.getImages().isEmpty()) {
                        hotelInfo.put("imageUrl", hotel.getImages().get(0).getImageUrl());
                    }
                    dto.setHotel(hotelInfo);
                });
            } else if (type == ReviewableType.RESTAURANT) {
                restaurantRepository.findById(reviewableId).ifPresent(restaurant -> {
                    Map<String, Object> restaurantInfo = new HashMap<>();
                    restaurantInfo.put("id", restaurant.getId());
                    restaurantInfo.put("name", restaurant.getName());
                    if (restaurant.getImages() != null && !restaurant.getImages().isEmpty()) {
                        restaurantInfo.put("imageUrl", restaurant.getImages().get(0).getImageUrl());
                    }
                    dto.setRestaurant(restaurantInfo);
                });
            }
        }

        return dto;
    }

    @Transactional
    public ReviewDTO updateReview(UUID reviewId, String userEmail, CreateReviewRequest request) {
        Review review = reviewRepository.findById(reviewId)
            .orElseThrow(() -> new ResourceNotFoundException("Review", "id", reviewId));
        
        User user = userRepository.findByEmail(userEmail)
            .orElseThrow(() -> new ResourceNotFoundException("User", "email", userEmail));
        
        if (!review.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("You can only update your own reviews");
        }
        
        review.setRating(request.getRating());
        review.setComment(request.getComment());
        if (request.getImages() != null) {
            review.setImages(request.getImages());
        }
        
        Review updated = reviewRepository.save(review);
        
        // Update ratings
        ReviewableType type = review.getReviewableType();
        UUID reviewableId = review.getReviewableId();
        
        if (type == ReviewableType.SPOT) {
            updateSpotRating(reviewableId);
        } else if (type == ReviewableType.HOTEL) {
            updateHotelRating(reviewableId);
        } else if (type == ReviewableType.RESTAURANT) {
            updateRestaurantRating(reviewableId);
        }
        
        return convertToDTO(updated);
    }

    @Transactional(readOnly = true)
    public List<ReviewDTO> getUserReviews(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
            .orElseThrow(() -> new ResourceNotFoundException("User", "email", userEmail));
        List<Review> reviews = reviewRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        return reviews.stream()
            .map(review -> convertToDTO(review, true))
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Integer getUserReviewsCount(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
            .orElseThrow(() -> new ResourceNotFoundException("User", "email", userEmail));
        return reviewRepository.countByUserId(user.getId());
    }

    
}
