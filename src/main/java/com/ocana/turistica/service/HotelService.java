package com.ocana.turistica.service;

import com.ocana.turistica.dto.HotelDTO;
import com.ocana.turistica.exception.ResourceNotFoundException;
import com.ocana.turistica.model.Hotel;
import com.ocana.turistica.model.enums.HotelPriceRange;
import com.ocana.turistica.repository.HotelRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class HotelService {

    @Autowired
    private HotelRepository hotelRepository;

    @Transactional(readOnly = true)
    public Page<HotelDTO> getAllHotels(Integer stars, String priceRange, Pageable pageable) {
        Page<Hotel> hotels;

        if (stars != null && priceRange != null) {
            HotelPriceRange range = HotelPriceRange.valueOf(priceRange.toUpperCase());
            hotels = hotelRepository.findByStarsAndPriceRangeAndIsActiveTrue(stars, range, pageable);
        } else if (stars != null) {
            hotels = hotelRepository.findByStarsAndIsActiveTrue(stars, pageable);
        } else if (priceRange != null) {
            HotelPriceRange range = HotelPriceRange.valueOf(priceRange.toUpperCase());
            hotels = hotelRepository.findByPriceRangeAndIsActiveTrue(range, pageable);
        } else {
            hotels = hotelRepository.findByIsActiveTrue(pageable);
        }

        return hotels.map(this::convertToDTO);
    }

    @Transactional(readOnly = true)
    public HotelDTO getHotelById(UUID id) {
        Hotel hotel = hotelRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", id));

        if (!hotel.getIsActive()) {
            throw new ResourceNotFoundException("Hotel", "id", id);
        }

        return convertToDTO(hotel);
    }

    @Transactional(readOnly = true)
    public Page<HotelDTO> searchHotels(String query, Pageable pageable) {
        Page<Hotel> hotels = hotelRepository.search(query, pageable);
        return hotels.map(this::convertToDTO);
    }

    @Transactional(readOnly = true)
    public List<HotelDTO> getNearbyHotels(Double latitude, Double longitude, Double radiusKm) {
        double latDelta = radiusKm / 111.0;
        double lngDelta = radiusKm / (111.0 * Math.cos(Math.toRadians(latitude)));

        double minLat = latitude - latDelta;
        double maxLat = latitude + latDelta;
        double minLng = longitude - lngDelta;
        double maxLng = longitude + lngDelta;

        List<Hotel> hotels = hotelRepository.findNearbyHotels(minLat, maxLat, minLng, maxLng);

        return hotels.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    public HotelDTO convertToDTO(Hotel hotel) {
        HotelDTO dto = new HotelDTO();
        dto.setId(hotel.getId());
        dto.setName(hotel.getName());
        dto.setDescription(hotel.getDescription());
        dto.setAddress(hotel.getAddress());
        dto.setLatitude(hotel.getLatitude());
        dto.setLongitude(hotel.getLongitude());
        dto.setPhone(hotel.getPhone());
        dto.setEmail(hotel.getEmail());
        dto.setWebsite(hotel.getWebsite());
        dto.setStars(hotel.getStars());
        dto.setPriceRange(hotel.getPriceRange().name());
        dto.setAmenities(hotel.getAmenities());
        dto.setAvgRating(hotel.getAvgRating());
        dto.setReviewCount(hotel.getReviewCount());
        dto.setIsVerified(hotel.getIsVerified());
        dto.setCreatedAt(hotel.getCreatedAt());
        
        // Mapear imágenes
        if (hotel.getImages() != null && !hotel.getImages().isEmpty()) {
            dto.setImages(hotel.getImages().stream()
                .map(img -> img.getImageUrl())
                .collect(java.util.stream.Collectors.toList()));
        }
        
        return dto;
    }
}
