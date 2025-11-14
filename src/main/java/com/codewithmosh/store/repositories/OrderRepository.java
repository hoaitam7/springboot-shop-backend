package com.codewithmosh.store.repositories;

import com.codewithmosh.store.entities.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // Tìm đơn hàng theo User ID
    List<Order> findByUserId(Long userId);

    // --- Bổ sung FETCH JOIN để tránh lỗi LazyInitializationException ---

    /**
     * Tải tất cả Order cùng với OrderItem của chúng (Eager Fetching).
     */
    @Query("SELECT o FROM Order o JOIN FETCH o.items")
    List<Order> findAllOrdersWithItems();

    /**
     * Tải một Order cụ thể theo ID cùng với OrderItem của nó (Eager Fetching).
     */
    @Query("SELECT o FROM Order o JOIN FETCH o.items WHERE o.id = :orderId")
    Optional<Order> findByIdWithItems(Long orderId);

    @Query("SELECT o FROM Order o JOIN FETCH o.items oi JOIN FETCH oi.product WHERE o.id = :orderId")
    Optional<Order> findByIdForUpdateStatus(Long orderId); // Phương thức mới
}

