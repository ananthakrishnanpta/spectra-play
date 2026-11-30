package com.qshop.ecommerce.dto;

import java.math.BigDecimal;


public record ProductResponse (
    Long id,
    String name,
    String description,
    BigDecimal price,
    Integer stockQuantity,
    String imageUrl,
    String category,
    String brand,
    String badge,
    Integer pointsEarned
){}


