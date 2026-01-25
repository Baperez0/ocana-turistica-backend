package com.ocana.turistica.dto.request;

import com.ocana.turistica.model.OpeningHours;
import com.ocana.turistica.model.enums.RestaurantPriceRange;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateRestaurantRequest {

    @NotBlank(message = "Name is required")
    private String name;

    private String description;

    private String cuisineType;

    @NotBlank(message = "Address is required")
    private String address;

    @NotNull(message = "Latitude is required")
    private Double latitude;

    @NotNull(message = "Longitude is required")
    private Double longitude;

    private String phone;

    private Map<String, OpeningHours> openingHours;

    @NotNull(message = "Price range is required")
    private RestaurantPriceRange priceRange;
}
