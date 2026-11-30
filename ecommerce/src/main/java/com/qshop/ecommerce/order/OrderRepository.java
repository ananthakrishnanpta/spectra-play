package com.qshop.ecommerce.order;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<ShopOrder, Long> {

    @EntityGraph(attributePaths = "items")
    List<ShopOrder> findByUserIdOrderByCreatedAtDesc(Long userId);

    @EntityGraph(attributePaths = "items")
    List<ShopOrder> findAllByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = "items")
    List<ShopOrder> findByUserIdAndStatus(Long userId, OrderStatus status);

    @EntityGraph(attributePaths = {"items", "user"})
    Optional<ShopOrder> findWithDetailsById(Long id);
}
