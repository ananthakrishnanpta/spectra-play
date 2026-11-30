package com.qshop.ecommerce.order;

import com.qshop.ecommerce.rbac.Has;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    @PreAuthorize(Has.ORDER_READ)
    public List<OrderResponse> list() {
        return orderService.list();
    }

    @GetMapping("/{id}")
    @PreAuthorize(Has.ORDER_READ)
    public OrderResponse get(@PathVariable Long id) {
        return orderService.get(id);
    }
}
