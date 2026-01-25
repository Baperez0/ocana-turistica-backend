package com.ocana.turistica.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventDTO {

    private UUID id;
    private String title;
    private String description;
    private String imageUrl;
    private String category;
    private String location;
    private Double latitude;
    private Double longitude;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Boolean isFree;
    private BigDecimal price;
    private UserDTO organizer;
    private String status;
    private LocalDateTime createdAt;
}
