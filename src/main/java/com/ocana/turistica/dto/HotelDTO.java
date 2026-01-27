package com.ocana.turistica.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HotelDTO {

    private UUID id;
    private String name;
    private String description;
    private String address;
    private Double latitude;
    private Double longitude;
    private String phone;
    private String email;
    private String website;
    private Integer stars;
    private String priceRange;
    private List<String> amenities;
    private BigDecimal avgRating;
    private Integer reviewCount;
    private Boolean isVerified;
    private LocalDateTime createdAt;
    private List<String> images;  // Agregado para las imágenes
}
