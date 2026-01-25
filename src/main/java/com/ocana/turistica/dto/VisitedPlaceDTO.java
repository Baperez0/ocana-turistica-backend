package com.ocana.turistica.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VisitedPlaceDTO {

    private UUID id;
    private String placeType;
    private UUID placeId;
    private String name;
    private String imageUrl;
    private LocalDateTime visitedAt;
    private String notes;
}
