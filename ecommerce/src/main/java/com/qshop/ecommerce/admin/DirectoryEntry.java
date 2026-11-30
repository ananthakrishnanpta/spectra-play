package com.qshop.ecommerce.admin;

import java.time.LocalDateTime;
import java.util.List;

public record DirectoryEntry(
        Long id,
        String username,
        String email,
        boolean enabled,
        int loyaltyPoints,
        int tierLevel,
        String tier,
        LocalDateTime createdAt,
        List<String> roles,
        List<String> permissions
) {
}
