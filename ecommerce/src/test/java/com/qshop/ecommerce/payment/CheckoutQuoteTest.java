package com.qshop.ecommerce.payment;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CheckoutQuoteTest {

    @Test
    void capsRedeemedPointsAtTenPercentRoundedDown() {
        CheckoutQuote quote = CheckoutQuote.price(
                List.of(new CheckoutQuote.Line(new BigDecimal("4999"), 1, 80)),
                5000,
                true
        );
        assertEquals(new BigDecimal("4999"), quote.subtotal());
        assertEquals(499, quote.pointsRedeemed());
        assertEquals(new BigDecimal("4500"), quote.total());
        assertEquals(80, quote.loyaltyPoints());
    }

    @Test
    void addsMultiItemPointsForThreeProducts() {
        CheckoutQuote quote = CheckoutQuote.price(List.of(
                new CheckoutQuote.Line(new BigDecimal("499"), 1, 10),
                new CheckoutQuote.Line(new BigDecimal("999"), 1, 15),
                new CheckoutQuote.Line(new BigDecimal("1299"), 1, 20)
        ), 0, false);
        assertEquals(45 + 40, quote.loyaltyPoints());
        assertEquals(0, quote.pointsRedeemed());
    }

    @Test
    void signatureMatchesRazorpayPayload() {
        String secret = "test_secret";
        String payload = "order_test_1|pay_test_1";
        String signature = Signatures.hmacSha256Hex(secret, payload);
        assertEquals("4ff18c7c3f955cc3c2bcb682411489df14e0d3b5fff455794c525df6e2465ae5", signature);
        assertEquals(true, Signatures.matches(signature, signature));
        assertEquals(false, Signatures.matches(signature, signature + "x"));
    }
}
