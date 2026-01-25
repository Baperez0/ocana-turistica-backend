package com.ocana.turistica.service;

import com.ocana.turistica.dto.FavoriteDTO;
import com.ocana.turistica.exception.BadRequestException;
import com.ocana.turistica.exception.ResourceNotFoundException;
import com.ocana.turistica.model.*;
import com.ocana.turistica.model.enums.FavoritableType;
import com.ocana.turistica.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class FavoriteService {

    @Autowired
    private FavoriteRepository favoriteRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TouristSpotRepository touristSpotRepository;

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private AuthService authService;

    @Transactional(readOnly = true)
    public List<FavoriteDTO> getUserFavorites(String email) {
        User user = authService.getUserByEmail(email);
        List<Favorite> favorites = favoriteRepository.findByUserId(user.getId());
        return favorites.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<FavoriteDTO> getUserFavoritesByType(String email, FavoritableType type) {
        User user = authService.getUserByEmail(email);
        List<Favorite> favorites = favoriteRepository.findByUserIdAndFavoritableType(user.getId(), type);
        return favorites.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    @Transactional
    public FavoriteDTO addFavoriteSpot(String email, UUID spotId) {
        touristSpotRepository.findById(spotId)
            .orElseThrow(() -> new ResourceNotFoundException("TouristSpot", "id", spotId));
        return addFavorite(email, FavoritableType.SPOT, spotId);
    }

    @Transactional
    public FavoriteDTO addFavoriteHotel(String email, UUID hotelId) {
        hotelRepository.findById(hotelId)
            .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", hotelId));
        return addFavorite(email, FavoritableType.HOTEL, hotelId);
    }

    @Transactional
    public FavoriteDTO addFavoriteRestaurant(String email, UUID restaurantId) {
        restaurantRepository.findById(restaurantId)
            .orElseThrow(() -> new ResourceNotFoundException("Restaurant", "id", restaurantId));
        return addFavorite(email, FavoritableType.RESTAURANT, restaurantId);
    }

    private FavoriteDTO addFavorite(String email, FavoritableType type, UUID favoritableId) {
        User user = authService.getUserByEmail(email);

        if (favoriteRepository.existsByUserIdAndFavoritableTypeAndFavoritableId(user.getId(), type, favoritableId)) {
            throw new BadRequestException("Already in favorites");
        }

        Favorite favorite = new Favorite();
        favorite.setUser(user);
        favorite.setFavoritableType(type);
        favorite.setFavoritableId(favoritableId);

        Favorite saved = favoriteRepository.save(favorite);
        return convertToDTO(saved);
    }

    @Transactional
    public Map<String, String> removeFavoriteSpot(String email, UUID spotId) {
        return removeFavorite(email, FavoritableType.SPOT, spotId);
    }

    @Transactional
    public Map<String, String> removeFavoriteHotel(String email, UUID hotelId) {
        return removeFavorite(email, FavoritableType.HOTEL, hotelId);
    }

    @Transactional
    public Map<String, String> removeFavoriteRestaurant(String email, UUID restaurantId) {
        return removeFavorite(email, FavoritableType.RESTAURANT, restaurantId);
    }

    private Map<String, String> removeFavorite(String email, FavoritableType type, UUID favoritableId) {
        User user = authService.getUserByEmail(email);

        Favorite favorite = favoriteRepository.findByUserIdAndFavoritableTypeAndFavoritableId(
            user.getId(), type, favoritableId
        ).orElseThrow(() -> new ResourceNotFoundException("Favorite", "id", favoritableId));

        favoriteRepository.delete(favorite);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Removed from favorites");
        return response;
    }

    @Transactional(readOnly = true)
    public boolean isFavorite(String email, FavoritableType type, UUID favoritableId) {
        User user = authService.getUserByEmail(email);
        return favoriteRepository.existsByUserIdAndFavoritableTypeAndFavoritableId(user.getId(), type, favoritableId);
    }

    private FavoriteDTO convertToDTO(Favorite favorite) {
        FavoriteDTO dto = new FavoriteDTO();
        dto.setId(favorite.getId());
        dto.setFavoritableType(favorite.getFavoritableType().name());
        dto.setFavoritableId(favorite.getFavoritableId());
        dto.setCreatedAt(favorite.getCreatedAt());

        // Get name and image based on type
        switch (favorite.getFavoritableType()) {
            case SPOT:
                touristSpotRepository.findById(favorite.getFavoritableId()).ifPresent(spot -> {
                    dto.setName(spot.getName());
                    if (spot.getImages() != null && !spot.getImages().isEmpty()) {
                        dto.setImageUrl(spot.getImages().get(0).getImageUrl());
                    }
                });
                break;
            case HOTEL:
                hotelRepository.findById(favorite.getFavoritableId()).ifPresent(hotel -> {
                    dto.setName(hotel.getName());
                });
                break;
            case RESTAURANT:
                restaurantRepository.findById(favorite.getFavoritableId()).ifPresent(restaurant -> {
                    dto.setName(restaurant.getName());
                });
                break;
            default:
                break;
        }

        return dto;
    }

    @Transactional(readOnly = true)
    public Integer getUserFavoritesCount(String email) {
        User user = authService.getUserByEmail(email);
        return favoriteRepository.countByUserId(user.getId());
    }
}
