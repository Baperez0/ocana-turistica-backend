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
public class TouristSpotDTO {

    private UUID id;
    private String name;
    private String description;
    private String shortDescription;
    private CategoryDTO category;
    private Double latitude;
    private Double longitude;
    private String address;
    private String phone;
    private String website;
    private Map<String, String> openingHours;
    private Boolean isFree;
    private BigDecimal price;
    private Boolean isVerified;
    private Boolean isFeatured;
    private BigDecimal avgRating;
    private Integer reviewCount;
    private String status;
    private List<SpotImageDTO> images;
    private LocalDateTime createdAt;
}
