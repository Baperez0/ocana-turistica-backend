package com.ocana.turistica.dto.request;

import com.ocana.turistica.model.OpeningHours;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateSpotRequest {

    @NotBlank(message = "Name is required")
    private String name;

    private String description;

    private String shortDescription;

    private UUID categoryId;

    @NotNull(message = "Latitude is required")
    private Double latitude;

    @NotNull(message = "Longitude is required")
    private Double longitude;

    private String address;

    private String phone;

    private String website;

    private Map<String, OpeningHours> openingHours;

    private Boolean isFree = true;

    private BigDecimal price;

    private List<String> imageUrls;
}
