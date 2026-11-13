package com.ocana.turistica.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateReviewRequest {

    @NotNull(message = "Rating is required")
    @DecimalMin(value = "1.0", message = "Rating must be at least 1")
    @DecimalMax(value = "5.0", message = "Rating must be at most 5")
    private BigDecimal rating;

    @Size(max = 2000, message = "Comment must not exceed 2000 characters")
    private String comment;

    @Size(max = 10, message = "Maximum 10 images allowed per review")
    private List<@Pattern(regexp = "^https://res\\.cloudinary\\.com/.+", message = "URL de imagen no permitida") @Size(max = 500) String> images;
}
