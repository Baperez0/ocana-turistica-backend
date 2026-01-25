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
public class ReviewDTO {

    private UUID id;
    private UserDTO user;
    private String reviewableType;
    private UUID reviewableId;
    private BigDecimal rating;
    private String comment;
    private List<String> images;
    private Boolean isVerified;
    private Integer helpfulCount;
    private LocalDateTime createdAt;

    private Map<String, Object> touristSpot;
    private Map<String, Object> hotel;
    private Map<String, Object> restaurant;
}
