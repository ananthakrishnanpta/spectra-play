package com.qshop.ecommerce.payment;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public record CheckoutQuote(
        BigDecimal subtotal,
        BigDecimal discount,
        int pointsRedeemed,
        BigDecimal total,
        int loyaltyPoints
) {
    public record Line(BigDecimal unitPrice, int quantity, int pointsEarned) {
    }

    public static CheckoutQuote price(List<Line> lines, int rewardPoints, boolean redeemPoints) {
        BigDecimal subtotal = lines.stream()
                .map(line -> line.unitPrice().multiply(BigDecimal.valueOf(line.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int redeemed = 0;
        if (redeemPoints && rewardPoints > 0 && subtotal.signum() > 0) {
            int cap = subtotal.divide(BigDecimal.TEN, 0, RoundingMode.DOWN).intValue();
            redeemed = Math.min(rewardPoints, Math.max(cap, 0));
        }
        BigDecimal total = subtotal.subtract(BigDecimal.valueOf(redeemed));
        if (total.compareTo(BigDecimal.ONE) < 0) {
            int restore = BigDecimal.ONE.subtract(total).setScale(0, RoundingMode.CEILING).intValue();
            redeemed = Math.max(0, redeemed - restore);
            total = subtotal.subtract(BigDecimal.valueOf(redeemed));
        }
        int quantity = lines.stream().mapToInt(Line::quantity).sum();
        int loyaltyPoints = lines.stream().mapToInt(line -> line.pointsEarned() * line.quantity()).sum();
        if (quantity >= 3) {
            loyaltyPoints += 40;
        }
        return new CheckoutQuote(subtotal, BigDecimal.valueOf(redeemed), redeemed, total, loyaltyPoints);
    }

    public static int multiItemBonusPoints(int quantity) {
        return quantity >= 3 ? 5 : 0;
    }

    public static int rewardPointsFromSpend(BigDecimal total, int quantity) {
        int fromSpend = total.divide(BigDecimal.valueOf(100), 0, RoundingMode.DOWN).intValue();
        return fromSpend + multiItemBonusPoints(quantity);
    }
}
