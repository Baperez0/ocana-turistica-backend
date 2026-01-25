package com.ocana.turistica.service;

import com.ocana.turistica.dto.SearchResultDTO;
import com.ocana.turistica.model.Hotel;
import com.ocana.turistica.model.Restaurant;
import com.ocana.turistica.model.TouristSpot;
import com.ocana.turistica.model.enums.SpotStatus;
import com.ocana.turistica.repository.HotelRepository;
import com.ocana.turistica.repository.RestaurantRepository;
import com.ocana.turistica.repository.TouristSpotRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class SearchService {

    @Autowired
    private TouristSpotRepository touristSpotRepository;

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Transactional(readOnly = true)
    public Page<SearchResultDTO> search(String query, String type, Pageable pageable) {
        List<SearchResultDTO> results = new ArrayList<>();

        if (type == null || type.equalsIgnoreCase("all") || type.equalsIgnoreCase("spots")) {
            Page<TouristSpot> spots = touristSpotRepository.searchByNameOrDescription(query, SpotStatus.ACTIVE, pageable);
            spots.forEach(spot -> results.add(convertSpotToSearchResult(spot)));
        }

        if (type == null || type.equalsIgnoreCase("all") || type.equalsIgnoreCase("hotels")) {
            Page<Hotel> hotels = hotelRepository.search(query, pageable);
            hotels.forEach(hotel -> results.add(convertHotelToSearchResult(hotel)));
        }

        if (type == null || type.equalsIgnoreCase("all") || type.equalsIgnoreCase("restaurants")) {
            Page<Restaurant> restaurants = restaurantRepository.search(query, pageable);
            restaurants.forEach(restaurant -> results.add(convertRestaurantToSearchResult(restaurant)));
        }

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), results.size());

        if (start > results.size()) {
            return new PageImpl<>(new ArrayList<>(), pageable, results.size());
        }

        return new PageImpl<>(results.subList(start, end), pageable, results.size());
    }

    private SearchResultDTO convertSpotToSearchResult(TouristSpot spot) {
        SearchResultDTO dto = new SearchResultDTO();
        dto.setId(spot.getId());
        dto.setType("SPOT");
        dto.setName(spot.getName());
        dto.setDescription(spot.getShortDescription() != null ? spot.getShortDescription() : spot.getDescription());
        dto.setAvgRating(spot.getAvgRating());
        dto.setReviewCount(spot.getReviewCount());
        dto.setLatitude(spot.getLatitude());
        dto.setLongitude(spot.getLongitude());
        if (spot.getImages() != null && !spot.getImages().isEmpty()) {
            dto.setImageUrl(spot.getImages().get(0).getImageUrl());
        }
        return dto;
    }

    private SearchResultDTO convertHotelToSearchResult(Hotel hotel) {
        SearchResultDTO dto = new SearchResultDTO();
        dto.setId(hotel.getId());
        dto.setType("HOTEL");
        dto.setName(hotel.getName());
        dto.setDescription(hotel.getDescription());
        dto.setAvgRating(hotel.getAvgRating());
        dto.setReviewCount(hotel.getReviewCount());
        dto.setLatitude(hotel.getLatitude());
        dto.setLongitude(hotel.getLongitude());
        return dto;
    }

    private SearchResultDTO convertRestaurantToSearchResult(Restaurant restaurant) {
        SearchResultDTO dto = new SearchResultDTO();
        dto.setId(restaurant.getId());
        dto.setType("RESTAURANT");
        dto.setName(restaurant.getName());
        dto.setDescription(restaurant.getDescription());
        dto.setAvgRating(restaurant.getAvgRating());
        dto.setReviewCount(restaurant.getReviewCount());
        dto.setLatitude(restaurant.getLatitude());
        dto.setLongitude(restaurant.getLongitude());
        return dto;
    }
}
