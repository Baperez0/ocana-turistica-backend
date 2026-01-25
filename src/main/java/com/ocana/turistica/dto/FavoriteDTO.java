package com.ocana.turistica.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FavoriteDTO {

    private UUID id;
    private String favoritableType;
    private UUID favoritableId;
    private String name;
    private String imageUrl;
    private LocalDateTime createdAt;
}
