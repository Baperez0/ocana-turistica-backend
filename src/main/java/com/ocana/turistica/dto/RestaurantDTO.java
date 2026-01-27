package com.ocana.turistica.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantDTO {

    private UUID id;
    private String name;
    private String description;
    private String cuisineType;
    private String address;
    private Double latitude;
    private Double longitude;
    private String phone;
    private Map<String, String> openingHours;
    private String priceRange;
    private BigDecimal avgRating;
    private Integer reviewCount;
    private Boolean isVerified;
    private LocalDateTime createdAt;
    private List<String> images;  // Agregado para las imágenes
}
