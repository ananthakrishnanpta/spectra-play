package com.qshop.ecommerce.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;


public record ProductRequest (

        @NotBlank(message = "Product name is required")
        @Size(max = 150, message = "Name cannot exceed 150 characters")
        String name,

        @Size(max = 1000, message = "Description cannot exceed 1000 characters")
        String description,

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.01", message = "Price must be greater than zero")
        BigDecimal price,

        @NotNull(message = "Stock quantity is required.")
        @PositiveOrZero(message = "Stock cannot be negative")
        Integer stockQuantity
){ }

// A record provides
//- constructor
//- Getters (accessors such as name())
//- equals(), hashCode(), toString(), etc...
//We use these here to make the DTOs immutable