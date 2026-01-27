package com.ocana.turistica.service;

import com.ocana.turistica.dto.RestaurantDTO;
import com.ocana.turistica.exception.ResourceNotFoundException;
import com.ocana.turistica.model.Restaurant;
import com.ocana.turistica.model.enums.RestaurantPriceRange;
import com.ocana.turistica.repository.RestaurantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class RestaurantService {

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Transactional(readOnly = true)
    public Page<RestaurantDTO> getAllRestaurants(String cuisine, String priceRange, Pageable pageable) {
        Page<Restaurant> restaurants;

        if (cuisine != null && priceRange != null) {
            RestaurantPriceRange range = RestaurantPriceRange.valueOf(priceRange.toUpperCase());
            restaurants = restaurantRepository.findByCuisineTypeAndPriceRangeAndIsActiveTrue(cuisine, range, pageable);
        } else if (cuisine != null) {
            restaurants = restaurantRepository.findByCuisineTypeAndIsActiveTrue(cuisine, pageable);
        } else if (priceRange != null) {
            RestaurantPriceRange range = RestaurantPriceRange.valueOf(priceRange.toUpperCase());
            restaurants = restaurantRepository.findByPriceRangeAndIsActiveTrue(range, pageable);
        } else {
            restaurants = restaurantRepository.findByIsActiveTrue(pageable);
        }

        return restaurants.map(this::convertToDTO);
    }

    @Transactional(readOnly = true)
    public RestaurantDTO getRestaurantById(UUID id) {
        Restaurant restaurant = restaurantRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Restaurant", "id", id));

        if (!restaurant.getIsActive()) {
            throw new ResourceNotFoundException("Restaurant", "id", id);
        }

        return convertToDTO(restaurant);
    }

    @Transactional(readOnly = true)
    public Page<RestaurantDTO> searchRestaurants(String query, Pageable pageable) {
        Page<Restaurant> restaurants = restaurantRepository.search(query, pageable);
        return restaurants.map(this::convertToDTO);
    }

    @Transactional(readOnly = true)
    public List<RestaurantDTO> getNearbyRestaurants(Double latitude, Double longitude, Double radiusKm) {
        double latDelta = radiusKm / 111.0;
        double lngDelta = radiusKm / (111.0 * Math.cos(Math.toRadians(latitude)));

        double minLat = latitude - latDelta;
        double maxLat = latitude + latDelta;
        double minLng = longitude - lngDelta;
        double maxLng = longitude + lngDelta;

        List<Restaurant> restaurants = restaurantRepository.findNearbyRestaurants(minLat, maxLat, minLng, maxLng);

        return restaurants.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    public RestaurantDTO convertToDTO(Restaurant restaurant) {
        RestaurantDTO dto = new RestaurantDTO();
        dto.setId(restaurant.getId());
        dto.setName(restaurant.getName());
        dto.setDescription(restaurant.getDescription());
        dto.setCuisineType(restaurant.getCuisineType());
        dto.setAddress(restaurant.getAddress());
        dto.setLatitude(restaurant.getLatitude());
        dto.setLongitude(restaurant.getLongitude());
        dto.setPhone(restaurant.getPhone());
        dto.setOpeningHours(restaurant.getOpeningHours());
        dto.setPriceRange(restaurant.getPriceRange().name());
        dto.setAvgRating(restaurant.getAvgRating());
        dto.setReviewCount(restaurant.getReviewCount());
        dto.setIsVerified(restaurant.getIsVerified());
        dto.setCreatedAt(restaurant.getCreatedAt());
        
        // Mapear imágenes
        if (restaurant.getImages() != null && !restaurant.getImages().isEmpty()) {
            dto.setImages(restaurant.getImages().stream()
                .map(img -> img.getImageUrl())
                .collect(java.util.stream.Collectors.toList()));
        }
        
        return dto;
    }
}
