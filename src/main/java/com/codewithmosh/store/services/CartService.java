package com.codewithmosh.store.services;

import com.codewithmosh.store.dtos.AddToCartRequestDTO;
import com.codewithmosh.store.dtos.CartDTO;

import java.util.Optional;

public interface CartService {

    /**
     * Lấy giỏ hàng hiện tại của người dùng. Nếu chưa có thì tạo mới.
     */
    CartDTO getOrCreateCart(Long userId);

    /**
     * Thêm sản phẩm mới hoặc cập nhật số lượng sản phẩm hiện có trong giỏ hàng.
     */
    CartDTO addItemToCart(Long userId, AddToCartRequestDTO requestDTO);

    /**
     * Cập nhật số lượng của một CartItem đã có trong giỏ hàng.
     */
    Optional<CartDTO> updateItemQuantity(Long userId, Long productId, int newQuantity);

    /**
     * Xóa một sản phẩm khỏi giỏ hàng.
     */
    CartDTO removeItemFromCart(Long userId, Long productId);

    /**
     * Xóa toàn bộ giỏ hàng của người dùng.
     */
    void clearCart(Long userId);
}
