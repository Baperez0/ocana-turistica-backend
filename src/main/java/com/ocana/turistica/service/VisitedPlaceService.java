package com.ocana.turistica.service;

import com.ocana.turistica.dto.VisitedPlaceDTO;
import com.ocana.turistica.exception.BadRequestException;
import com.ocana.turistica.exception.ResourceNotFoundException;
import com.ocana.turistica.model.*;
import com.ocana.turistica.model.enums.PlaceType;
import com.ocana.turistica.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class VisitedPlaceService {

    @Autowired
    private VisitedPlaceRepository visitedPlaceRepository;

    @Autowired
    private TouristSpotRepository touristSpotRepository;

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private AuthService authService;

    @Transactional(readOnly = true)
    public List<VisitedPlaceDTO> getUserVisitedPlaces(String email) {
        User user = authService.getUserByEmail(email);
        List<VisitedPlace> visitedPlaces = visitedPlaceRepository.findByUserIdOrderByVisitedAtDesc(user.getId());
        return visitedPlaces.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Integer getUserVisitedPlacesCount(String email) {
        User user = authService.getUserByEmail(email);
        return visitedPlaceRepository.countByUserId(user.getId());
    }

    @Transactional
    public VisitedPlaceDTO markSpotAsVisited(String email, UUID spotId, String notes) {
        touristSpotRepository.findById(spotId)
            .orElseThrow(() -> new ResourceNotFoundException("TouristSpot", "id", spotId));
        return markAsVisited(email, PlaceType.SPOT, spotId, notes);
    }

    @Transactional
    public VisitedPlaceDTO markHotelAsVisited(String email, UUID hotelId, String notes) {
        hotelRepository.findById(hotelId)
            .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", hotelId));
        return markAsVisited(email, PlaceType.HOTEL, hotelId, notes);
    }

    @Transactional
    public VisitedPlaceDTO markRestaurantAsVisited(String email, UUID restaurantId, String notes) {
        restaurantRepository.findById(restaurantId)
            .orElseThrow(() -> new ResourceNotFoundException("Restaurant", "id", restaurantId));
        return markAsVisited(email, PlaceType.RESTAURANT, restaurantId, notes);
    }

    private VisitedPlaceDTO markAsVisited(String email, PlaceType type, UUID placeId, String notes) {
        User user = authService.getUserByEmail(email);

        if (visitedPlaceRepository.existsByUserIdAndPlaceTypeAndPlaceId(user.getId(), type, placeId)) {
            throw new BadRequestException("Already marked as visited");
        }

        VisitedPlace visitedPlace = new VisitedPlace();
        visitedPlace.setUser(user);
        visitedPlace.setPlaceType(type);
        visitedPlace.setPlaceId(placeId);
        visitedPlace.setVisitedAt(LocalDateTime.now());
        visitedPlace.setNotes(notes);

        VisitedPlace saved = visitedPlaceRepository.save(visitedPlace);
        return convertToDTO(saved);
    }

    private VisitedPlaceDTO convertToDTO(VisitedPlace visitedPlace) {
        VisitedPlaceDTO dto = new VisitedPlaceDTO();
        dto.setId(visitedPlace.getId());
        dto.setPlaceType(visitedPlace.getPlaceType().name());
        dto.setPlaceId(visitedPlace.getPlaceId());
        dto.setVisitedAt(visitedPlace.getVisitedAt());
        dto.setNotes(visitedPlace.getNotes());

        // Get name and image based on type
        switch (visitedPlace.getPlaceType()) {
            case SPOT:
                touristSpotRepository.findById(visitedPlace.getPlaceId()).ifPresent(spot -> {
                    dto.setName(spot.getName());
                    if (spot.getImages() != null && !spot.getImages().isEmpty()) {
                        dto.setImageUrl(spot.getImages().get(0).getImageUrl());
                    }
                });
                break;
            case HOTEL:
                hotelRepository.findById(visitedPlace.getPlaceId()).ifPresent(hotel -> {
                    dto.setName(hotel.getName());
                });
                break;
            case RESTAURANT:
                restaurantRepository.findById(visitedPlace.getPlaceId()).ifPresent(restaurant -> {
                    dto.setName(restaurant.getName());
                });
                break;
            default:
                // Tipo de lugar no reconocido
                break;
        }

        return dto;
    }
}
