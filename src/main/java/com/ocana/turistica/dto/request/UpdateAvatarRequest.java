package com.ocana.turistica.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateAvatarRequest {

    @NotBlank(message = "Avatar URL is required")
    @Pattern(regexp = "^https://res\\.cloudinary\\.com/.+", message = "URL de imagen no permitida")
    @Size(max = 500)
    private String avatarUrl;
}
