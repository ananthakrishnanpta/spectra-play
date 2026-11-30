package com.qshop.ecommerce.order;

import java.math.BigDecimal;

public record OrderItemResponse(
        Long productId,
        String name,
        String category,
        BigDecimal unitPrice,
        int quantity,
        String imageUrl,
        int pointsEarned
) {
}
