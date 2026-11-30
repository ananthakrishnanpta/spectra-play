package com.qshop.ecommerce.payment;

import com.qshop.ecommerce.account.AccountResponse;
import com.qshop.ecommerce.order.OrderResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public final class PaymentDtos {

    private PaymentDtos() {
    }

    public record CheckoutItem(
            @NotNull Long productId,
            @NotNull @Min(1) @Max(8) Integer quantity
    ) {
    }

    public record CheckoutRequest(
            @NotEmpty @Size(max = 12) List<@Valid CheckoutItem> items,
            boolean redeemPoints
    ) {
    }

    public record VerifyRequest(
            @NotNull Long dbOrderId,
            @NotBlank String razorpayOrderId,
            @NotBlank String razorpayPaymentId,
            @NotBlank String razorpaySignature
    ) {
    }

    public record CancelRequest(@NotNull Long dbOrderId) {
    }

    public record PaymentSessionResponse(
            String mode,
            Long dbOrderId,
            String razorpayOrderId,
            int amount,
            String currency,
            String keyId,
            String merchantName,
            BigDecimal subtotal,
            BigDecimal discount,
            int pointsRedeemed,
            BigDecimal total,
            int loyaltyPointsPreview
    ) {
    }

    public record PaymentResultResponse(
            OrderResponse order,
            AccountResponse account,
            int loyaltyPointsFromProducts,
            int loyaltyPointsFromRewards,
            int rewardPointsFromOrder,
            List<String> rewardsCompleted,
            boolean alreadySettled
    ) {
    }
}
