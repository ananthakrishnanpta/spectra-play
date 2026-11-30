package com.qshop.ecommerce.order;

import com.qshop.ecommerce.rbac.AppPermission;
import com.qshop.ecommerce.security.CurrentUser;
import com.qshop.ecommerce.user.UserAccount;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class OrderService {

    private final CurrentUser currentUser;
    private final OrderRepository orderRepository;

    public OrderService(CurrentUser currentUser, OrderRepository orderRepository) {
        this.currentUser = currentUser;
        this.orderRepository = orderRepository;
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> list() {
        UserAccount user = currentUser.require();
        List<ShopOrder> orders = currentUser.has(AppPermission.ORDER_MANAGE.key())
                ? orderRepository.findAllByOrderByCreatedAtDesc()
                : orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        return orders.stream().map(OrderResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse get(Long id) {
        ShopOrder order = orderRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        UserAccount user = currentUser.require();
        if (!order.getUser().getId().equals(user.getId())
                && !currentUser.has(AppPermission.ORDER_MANAGE.key())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found");
        }
        return OrderResponse.from(order);
    }
}
