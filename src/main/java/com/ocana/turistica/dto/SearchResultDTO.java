package com.ocana.turistica.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SearchResultDTO {

    private UUID id;
    private String type;
    private String name;
    private String description;
    private String imageUrl;
    private BigDecimal avgRating;
    private Integer reviewCount;
    private Double latitude;
    private Double longitude;
}
