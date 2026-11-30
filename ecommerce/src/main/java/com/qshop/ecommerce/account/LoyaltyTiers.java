package com.qshop.ecommerce.account;

public final class LoyaltyTiers {

    public static final int POINTS_PER_TIER = 400;

    private LoyaltyTiers() {
    }

    public static int tierLevel(int loyaltyPoints) {
        return 1 + Math.max(0, loyaltyPoints) / POINTS_PER_TIER;
    }

    public static int pointsIntoTier(int loyaltyPoints) {
        return Math.max(0, loyaltyPoints) % POINTS_PER_TIER;
    }

    public static String tier(int tierLevel) {
        return switch (tierLevel) {
            case 1 -> "Bronze";
            case 2 -> "Silver";
            case 3 -> "Gold";
            case 4 -> "Platinum";
            default -> tierLevel > 4 ? "Diamond" : "Bronze";
        };
    }
}
