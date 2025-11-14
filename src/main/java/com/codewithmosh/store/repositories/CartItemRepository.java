package com.codewithmosh.store.repositories;
import com.codewithmosh.store.entities.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    /**
     * Tìm kiếm CartItem theo ID giỏ hàng (cartId) và ID sản phẩm (productId).
     * Dùng để kiểm tra xem sản phẩm đã có trong giỏ hàng chưa.
     */
    Optional<CartItem> findByCartIdAndProductId(Long cartId, Long productId);
}
