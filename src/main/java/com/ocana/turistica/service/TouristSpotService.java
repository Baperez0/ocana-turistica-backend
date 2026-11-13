package com.ocana.turistica.service;

import com.ocana.turistica.dto.SpotImageDTO;
import com.ocana.turistica.dto.TouristSpotDTO;
import com.ocana.turistica.exception.ResourceNotFoundException;
//import com.ocana.turistica.model.Category;
import com.ocana.turistica.model.SpotImage;
import com.ocana.turistica.model.TouristSpot;
import com.ocana.turistica.model.enums.SpotStatus;
import com.ocana.turistica.repository.TouristSpotRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class TouristSpotService {

    @Autowired
    private TouristSpotRepository touristSpotRepository;

    @Autowired
    private CategoryService categoryService;

    @Transactional(readOnly = true)
    public Page<TouristSpotDTO> getAllTouristSpots(Pageable pageable) {
        Page<TouristSpot> spots = touristSpotRepository.findByStatus(SpotStatus.ACTIVE, pageable);
        return spots.map(this::convertToDTO);
    }

    @Transactional(readOnly = true)
    public TouristSpotDTO getTouristSpotById(UUID id) {
        TouristSpot spot = touristSpotRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("TouristSpot", "id", id));

        if (spot.getStatus() != SpotStatus.ACTIVE) {
            throw new ResourceNotFoundException("TouristSpot", "id", id);
        }

        return convertToDTO(spot);
    }

    @Transactional(readOnly = true)
    public Page<TouristSpotDTO> getTouristSpotsByCategory(UUID categoryId, Pageable pageable) {
        Page<TouristSpot> spots = touristSpotRepository.findByCategoryIdAndStatus(categoryId, SpotStatus.ACTIVE, pageable);
        return spots.map(this::convertToDTO);
    }

    @Transactional(readOnly = true)
    public Page<TouristSpotDTO> searchTouristSpots(String query, Pageable pageable) {
        Page<TouristSpot> spots = touristSpotRepository.searchByNameOrDescription(query, SpotStatus.ACTIVE, pageable);
        return spots.map(this::convertToDTO);
    }

    @Transactional(readOnly = true)
    public List<TouristSpotDTO> getNearbySpots(Double latitude, Double longitude, Double radiusKm) {
        double latDelta = radiusKm / 111.0;
        double lngDelta = radiusKm / (111.0 * Math.cos(Math.toRadians(latitude)));

        double minLat = latitude - latDelta;
        double maxLat = latitude + latDelta;
        double minLng = longitude - lngDelta;
        double maxLng = longitude + lngDelta;

        List<TouristSpot> spots = touristSpotRepository.findNearbySpots(minLat, maxLat, minLng, maxLng, SpotStatus.ACTIVE);

        return spots.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TouristSpotDTO> getFeaturedSpots() {
        List<TouristSpot> spots = touristSpotRepository.findByIsFeaturedTrueAndStatus(SpotStatus.ACTIVE);
        return spots.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    public TouristSpotDTO convertToDTO(TouristSpot spot) {
        TouristSpotDTO dto = new TouristSpotDTO();
        dto.setId(spot.getId());
        dto.setName(spot.getName());
        dto.setDescription(spot.getDescription());
        dto.setShortDescription(spot.getShortDescription());
        dto.setLatitude(spot.getLatitude());
        dto.setLongitude(spot.getLongitude());
        dto.setAddress(spot.getAddress());
        dto.setPhone(spot.getPhone());
        dto.setWebsite(spot.getWebsite());
        dto.setOpeningHours(spot.getOpeningHours());
        dto.setIsFree(spot.getIsFree());
        dto.setPrice(spot.getPrice());
        dto.setIsVerified(spot.getIsVerified());
        dto.setIsFeatured(spot.getIsFeatured());
        dto.setAvgRating(spot.getAvgRating());
        dto.setReviewCount(spot.getReviewCount());
        dto.setStatus(spot.getStatus().name());
        dto.setCreatedAt(spot.getCreatedAt());

        if (spot.getCategory() != null) {
            dto.setCategory(categoryService.convertToDTO(spot.getCategory()));
        }

        if (spot.getImages() != null) {
            dto.setImages(spot.getImages().stream()
                .map(this::convertImageToDTO)
                .collect(Collectors.toList()));
        }

        return dto;
    }

    private SpotImageDTO convertImageToDTO(SpotImage image) {
        SpotImageDTO dto = new SpotImageDTO();
        dto.setId(image.getId());
        dto.setImageUrl(image.getImageUrl());
        dto.setIsPrimary(image.getIsPrimary());
        dto.setDisplayOrder(image.getDisplayOrder());
        return dto;
    }

    @Transactional
    public TouristSpotDTO addImageToSpot(UUID spotId, String imageUrl) {
        TouristSpot spot = touristSpotRepository.findById(spotId)
            .orElseThrow(() -> new ResourceNotFoundException("TouristSpot", "id", spotId));

        SpotImage image = new SpotImage();
        image.setTouristSpot(spot);
        image.setImageUrl(imageUrl);
        image.setIsPrimary(spot.getImages() == null || spot.getImages().isEmpty());
        image.setDisplayOrder(spot.getImages() != null ? spot.getImages().size() : 0);

        spot.getImages().add(image);
        TouristSpot saved = touristSpotRepository.save(spot);
        return convertToDTO(saved);
    }

    @Transactional
    public TouristSpotDTO removeImageFromSpot(UUID spotId, String imageUrl) {
        TouristSpot spot = touristSpotRepository.findById(spotId)
            .orElseThrow(() -> new ResourceNotFoundException("TouristSpot", "id", spotId));

        boolean removed = spot.getImages().removeIf(img -> img.getImageUrl().equals(imageUrl));
        if (!removed) {
            throw new ResourceNotFoundException("SpotImage", "imageUrl", imageUrl);
        }
        TouristSpot saved = touristSpotRepository.save(spot);
        return convertToDTO(saved);
    }
}
