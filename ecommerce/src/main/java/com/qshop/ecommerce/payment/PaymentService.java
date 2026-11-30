package com.qshop.ecommerce.payment;

import com.qshop.ecommerce.entity.Product;
import com.qshop.ecommerce.account.AccountService;
import com.qshop.ecommerce.order.OrderItem;
import com.qshop.ecommerce.order.OrderRepository;
import com.qshop.ecommerce.order.OrderResponse;
import com.qshop.ecommerce.order.OrderStatus;
import com.qshop.ecommerce.order.PaymentMode;
import com.qshop.ecommerce.order.ShopOrder;
import com.qshop.ecommerce.repository.ProductRepository;
import com.qshop.ecommerce.security.CurrentUser;
import com.qshop.ecommerce.user.UserAccount;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class PaymentService {

    private final CurrentUser currentUser;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final AccountService accountService;
    private final RazorpayClient razorpayClient;

    public PaymentService(
            CurrentUser currentUser,
            ProductRepository productRepository,
            OrderRepository orderRepository,
            AccountService accountService,
            RazorpayClient razorpayClient) {
        this.currentUser = currentUser;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.accountService = accountService;
        this.razorpayClient = razorpayClient;
    }

    @Transactional
    public PaymentDtos.PaymentSessionResponse create(PaymentDtos.CheckoutRequest request) {
        if (!razorpayClient.enabled()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Razorpay is not configured");
        }
        UserAccount user = currentUser.require();
        Map<Long, Integer> quantities = merge(request.items());
        List<Product> products = new ArrayList<>();
        List<CheckoutQuote.Line> lines = new ArrayList<>();
        for (Long productId : quantities.keySet().stream().sorted().toList()) {
            Product product = productRepository.lockById(productId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Product not found"));
            int quantity = quantities.get(productId);
            if (product.getStockQuantity() < quantity) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        product.getName() + " has " + product.getStockQuantity() + " left");
            }
            product.setStockQuantity(product.getStockQuantity() - quantity);
            products.add(product);
            lines.add(new CheckoutQuote.Line(
                    product.getPrice(),
                    quantity,
                    product.getPointsEarned() == null ? 0 : product.getPointsEarned()));
        }

        CheckoutQuote quote = CheckoutQuote.price(lines, user.getRewardPoints(), request.redeemPoints());
        if (quote.pointsRedeemed() > 0) {
            user.setRewardPoints(user.getRewardPoints() - quote.pointsRedeemed());
        }

        ShopOrder order = new ShopOrder();
        order.setUser(user);
        order.setStatus(OrderStatus.PENDING);
        order.setSubtotal(quote.subtotal());
        order.setDiscount(quote.discount());
        order.setPointsRedeemed(quote.pointsRedeemed());
        order.setTotalAmount(quote.total());
        order.setCurrency(razorpayClient.currency());
        order.setStockHeld(true);
        for (int index = 0; index < products.size(); index++) {
            Product product = products.get(index);
            CheckoutQuote.Line line = lines.get(index);
            OrderItem item = new OrderItem();
            item.setProductId(product.getId());
            item.setName(product.getName());
            item.setCategory(product.getCategory());
            item.setUnitPrice(product.getPrice());
            item.setQuantity(line.quantity());
            item.setImageUrl(product.getImageUrl());
            item.setPointsEarned(product.getPointsEarned() == null ? 0 : product.getPointsEarned());
            order.addItem(item);
        }

        order.setPaymentMode(PaymentMode.RAZORPAY);
        orderRepository.save(order);

        int paise = quote.total().movePointRight(2).setScale(0, RoundingMode.HALF_UP).intValueExact();
        String razorpayOrderId = razorpayClient.createOrder(paise, "nl" + order.getId());
        order.setRazorpayOrderId(razorpayOrderId);

        return new PaymentDtos.PaymentSessionResponse(
                "razorpay",
                order.getId(),
                order.getRazorpayOrderId(),
                paise,
                order.getCurrency(),
                razorpayClient.keyId(),
                "Northline",
                quote.subtotal(),
                quote.discount(),
                quote.pointsRedeemed(),
                quote.total(),
                quote.loyaltyPoints()
        );
    }

    @Transactional
    public PaymentDtos.PaymentResultResponse verify(PaymentDtos.VerifyRequest request) {
        ShopOrder order = owned(request.dbOrderId());
        if (!order.getRazorpayOrderId().equals(request.razorpayOrderId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Order id does not match");
        }
        if (order.getStatus() == OrderStatus.PAID) {
            return settled(order);
        }
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This order is no longer payable");
        }
        String expected = Signatures.hmacSha256Hex(
                razorpayClient.keySecret(),
                request.razorpayOrderId() + "|" + request.razorpayPaymentId());
        if (!Signatures.matches(expected, request.razorpaySignature())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Payment signature did not match");
        }
        return settle(order, request.razorpayPaymentId());
    }

    @Transactional
    public OrderResponse cancel(PaymentDtos.CancelRequest request) {
        ShopOrder order = owned(request.dbOrderId());
        if (order.getStatus() != OrderStatus.PENDING) {
            return OrderResponse.from(order);
        }
        release(order);
        order.setStatus(OrderStatus.CANCELLED);
        return OrderResponse.from(order);
    }

    private PaymentDtos.PaymentResultResponse settle(ShopOrder order, String paymentId) {
        if (order.isRewardsGranted()) {
            return settled(order);
        }
        UserAccount user = order.getUser();
        int quantity = order.getItems().stream().mapToInt(OrderItem::getQuantity).sum();
        int loyaltyPoints = loyaltyPoints(order);
        int rewardPoints = CheckoutQuote.rewardPointsFromSpend(order.getTotalAmount(), quantity);
        int pointsBefore = user.getLoyaltyPoints();
        user.setLoyaltyPoints(user.getLoyaltyPoints() + loyaltyPoints);
        user.setRewardPoints(user.getRewardPoints() + rewardPoints);
        order.setStatus(OrderStatus.PAID);
        order.setRazorpayPaymentId(paymentId);
        order.setLoyaltyPointsAwarded(loyaltyPoints);
        order.setRewardsGranted(true);
        order.setStockHeld(false);
        List<String> rewards = accountService.claim(user);
        int rewardLoyalty = user.getLoyaltyPoints() - pointsBefore - loyaltyPoints;
        return new PaymentDtos.PaymentResultResponse(
                OrderResponse.from(order),
                accountService.present(user),
                loyaltyPoints,
                rewardLoyalty,
                rewardPoints,
                rewards,
                false
        );
    }

    private PaymentDtos.PaymentResultResponse settled(ShopOrder order) {
        return new PaymentDtos.PaymentResultResponse(
                OrderResponse.from(order),
                accountService.present(order.getUser()),
                order.getLoyaltyPointsAwarded(),
                0,
                0,
                List.of(),
                true
        );
    }

    private void release(ShopOrder order) {
        if (!order.isStockHeld()) {
            return;
        }
        for (OrderItem item : order.getItems()) {
            productRepository.lockById(item.getProductId()).ifPresent(product ->
                    product.setStockQuantity(product.getStockQuantity() + item.getQuantity()));
        }
        if (order.getPointsRedeemed() > 0) {
            UserAccount buyer = order.getUser();
            buyer.setRewardPoints(buyer.getRewardPoints() + order.getPointsRedeemed());
        }
        order.setStockHeld(false);
    }

    private ShopOrder owned(Long id) {
        ShopOrder order = orderRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        UserAccount user = currentUser.require();
        if (!order.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found");
        }
        return order;
    }

    private Map<Long, Integer> merge(List<PaymentDtos.CheckoutItem> items) {
        Map<Long, Integer> quantities = new LinkedHashMap<>();
        for (PaymentDtos.CheckoutItem item : items) {
            quantities.merge(item.productId(), item.quantity(), Integer::sum);
        }
        for (int quantity : quantities.values()) {
            if (quantity > 8) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Only 8 of each product per order");
            }
        }
        return quantities;
    }

    private int loyaltyPoints(ShopOrder order) {
        int quantity = order.getItems().stream().mapToInt(OrderItem::getQuantity).sum();
        int points = order.getItems().stream().mapToInt(item -> item.getPointsEarned() * item.getQuantity()).sum();
        if (quantity >= 3) {
            points += 40;
        }
        return points;
    }
}
