package com.qshop.ecommerce.account;

public record RewardView(
        String code,
        String title,
        String detail,
        int progress,
        int goal,
        int loyaltyPoints,
        int rewardPoints,
        boolean completed
) {
}
