package com.qshop.ecommerce.account;

import java.util.List;

public record AccountResponse(
        Long id,
        String username,
        String email,
        List<String> roles,
        List<String> permissions,
        int loyaltyPoints,
        int tierLevel,
        int pointsIntoTier,
        int pointsPerTier,
        String tier,
        int rewardPoints,
        int productsViewed,
        List<RewardView> rewards
) {
}
