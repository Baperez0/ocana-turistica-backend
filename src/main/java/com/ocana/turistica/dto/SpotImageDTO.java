package com.ocana.turistica.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SpotImageDTO {

    private UUID id;
    private String imageUrl;
    private Boolean isPrimary;
    private Integer displayOrder;
}
