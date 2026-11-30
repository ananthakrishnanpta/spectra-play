package com.qshop.ecommerce.catalog;

import com.qshop.ecommerce.entity.ProductBadge;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProductProfileRequest(
        @NotBlank @Size(max = 40) String category,
        @NotBlank @Size(max = 60) String brand,
        @NotNull ProductBadge badge,
        @NotNull @Min(0) @Max(2000) Integer pointsEarned
) {
}
