package com.qshop.ecommerce.payment;

import com.qshop.ecommerce.order.OrderResponse;
import com.qshop.ecommerce.rbac.Has;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/orders")
    @PreAuthorize(Has.PAYMENT_CREATE)
    public PaymentDtos.PaymentSessionResponse create(@Valid @RequestBody PaymentDtos.CheckoutRequest request) {
        return paymentService.create(request);
    }

    @PostMapping("/verify")
    @PreAuthorize(Has.PAYMENT_CREATE)
    public PaymentDtos.PaymentResultResponse verify(@Valid @RequestBody PaymentDtos.VerifyRequest request) {
        return paymentService.verify(request);
    }

    @PostMapping("/cancel")
    @PreAuthorize(Has.PAYMENT_CREATE)
    public OrderResponse cancel(@Valid @RequestBody PaymentDtos.CancelRequest request) {
        return paymentService.cancel(request);
    }
}
