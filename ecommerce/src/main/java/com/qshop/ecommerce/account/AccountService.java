package com.qshop.ecommerce.account;

import com.qshop.ecommerce.order.OrderRepository;
import com.qshop.ecommerce.order.OrderStatus;
import com.qshop.ecommerce.order.ShopOrder;
import com.qshop.ecommerce.rbac.Permission;
import com.qshop.ecommerce.rbac.Role;
import com.qshop.ecommerce.repository.ProductRepository;
import com.qshop.ecommerce.security.CurrentUser;
import com.qshop.ecommerce.user.UserAccount;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class AccountService {

    private final CurrentUser currentUser;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public AccountService(
            CurrentUser currentUser,
            OrderRepository orderRepository,
            ProductRepository productRepository) {
        this.currentUser = currentUser;
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public AccountResponse me() {
        return present(currentUser.require());
    }

    @Transactional
    public AccountResponse sync() {
        UserAccount user = currentUser.require();
        claim(user);
        return present(user);
    }

    @Transactional
    public AccountResponse recordView(Long productId) {
        if (!productRepository.existsById(productId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
        }
        UserAccount user = currentUser.require();
        user.getViewedProductIds().add(productId);
        claim(user);
        return present(user);
    }

    public List<String> claim(UserAccount user) {
        List<ShopOrder> paid = orderRepository.findByUserIdAndStatus(user.getId(), OrderStatus.PAID);
        List<String> unlocked = new ArrayList<>();
        for (Reward reward : Reward.values()) {
            if (progress(user, paid, reward) < reward.goal()) {
                continue;
            }
            if (user.getCompletedRewards().add(reward.name())) {
                user.setLoyaltyPoints(user.getLoyaltyPoints() + reward.loyaltyPoints());
                user.setRewardPoints(user.getRewardPoints() + reward.rewardPoints());
                unlocked.add(reward.title());
            }
        }
        return unlocked;
    }

    public AccountResponse present(UserAccount user) {
        List<ShopOrder> paid = orderRepository.findByUserIdAndStatus(user.getId(), OrderStatus.PAID);
        List<String> roles = user.getRoles().stream().map(Role::getName).sorted().toList();
        List<String> permissions = user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(Permission::getName)
                .distinct()
                .sorted()
                .toList();
        List<RewardView> rewards = new ArrayList<>();
        for (Reward reward : Reward.values()) {
            rewards.add(new RewardView(
                    reward.name(),
                    reward.title(),
                    reward.detail(),
                    progress(user, paid, reward),
                    reward.goal(),
                    reward.loyaltyPoints(),
                    reward.rewardPoints(),
                    user.getCompletedRewards().contains(reward.name())
            ));
        }
        int tierLevel = LoyaltyTiers.tierLevel(user.getLoyaltyPoints());
        return new AccountResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                roles,
                permissions,
                user.getLoyaltyPoints(),
                tierLevel,
                LoyaltyTiers.pointsIntoTier(user.getLoyaltyPoints()),
                LoyaltyTiers.POINTS_PER_TIER,
                LoyaltyTiers.tier(tierLevel),
                user.getRewardPoints(),
                user.getViewedProductIds().size(),
                rewards
        );
    }

    private int progress(UserAccount user, List<ShopOrder> paid, Reward reward) {
        return switch (reward) {
            case WELCOME -> 1;
            case BROWSE -> Math.min(user.getViewedProductIds().size(), reward.goal());
            case FIRST_ORDER -> paid.isEmpty() ? 0 : 1;
            case BIGGER_BASKET -> paid.stream().anyMatch(order -> quantity(order) >= 3) ? 1 : 0;
            case LARGE_ORDER -> paid.stream().anyMatch(order ->
                    order.getTotalAmount().compareTo(new BigDecimal("15000")) >= 0) ? 1 : 0;
            case THREE_CATEGORIES -> Math.min(categories(paid).size(), reward.goal());
        };
    }

    private int quantity(ShopOrder order) {
        return order.getItems().stream().mapToInt(item -> item.getQuantity()).sum();
    }

    private Set<String> categories(List<ShopOrder> paid) {
        Set<String> categories = new HashSet<>();
        for (ShopOrder order : paid) {
            order.getItems().forEach(item -> categories.add(item.getCategory()));
        }
        return categories;
    }
}
