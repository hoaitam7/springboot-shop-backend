package com.codewithmosh.store.controller;

import com.codewithmosh.store.dtos.AddToCartRequestDTO;
import com.codewithmosh.store.dtos.CartDTO;
import com.codewithmosh.store.services.CartService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/carts")

public class CartController {

    private final CartService cartService;

    // Giả định: User ID sẽ được lấy từ context bảo mật (JWT)
    // Hiện tại, ta sẽ dùng một placeholder userId = 1L
    private final Long HARDCODED_USER_ID = 1L;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // --- READ OPERATION ---

    /**
     * GET /carts/me: Lấy giỏ hàng của người dùng hiện tại (hoặc tạo mới nếu chưa có).
     */
    @GetMapping("/me")
    public CartDTO getMyCart() {
        return cartService.getOrCreateCart(HARDCODED_USER_ID);
    }

    // --- WRITE OPERATIONS (Thêm/Cập nhật sản phẩm) ---

    /**
     * POST /carts/items: Thêm sản phẩm vào giỏ hàng.
     * Nếu sản phẩm đã tồn tại, sẽ cộng dồn số lượng.
     */
    @PostMapping("/items")
    public ResponseEntity<CartDTO> addItemToCart(@RequestBody AddToCartRequestDTO requestDTO) {
        CartDTO updatedCart = cartService.addItemToCart(HARDCODED_USER_ID, requestDTO);
        return ResponseEntity.ok(updatedCart);
    }

    /**
     * PUT /carts/items/{productId}: Cập nhật số lượng của một sản phẩm đã có.
     * Query param 'quantity' là số lượng MỚI (chứ không phải cộng dồn).
     * @param productId ID sản phẩm
     * @param quantity Số lượng mới
     */
    @PutMapping("/items/{productId}")
    public ResponseEntity<CartDTO> updateItemQuantity(
            @PathVariable Long productId,
            @RequestParam("quantity") int quantity
    ) {
        return cartService.updateItemQuantity(HARDCODED_USER_ID, productId, quantity)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // --- DELETE OPERATIONS ---

    /**
     * DELETE /carts/items/{productId}: Xóa một sản phẩm cụ thể khỏi giỏ hàng.
     */
    @DeleteMapping("/items/{productId}")
    public ResponseEntity<CartDTO> removeItemFromCart(@PathVariable Long productId) {
        CartDTO updatedCart = cartService.removeItemFromCart(HARDCODED_USER_ID, productId);
        // Trả về 200 OK với thông tin giỏ hàng sau khi xóa
        return ResponseEntity.ok(updatedCart);
    }

    /**
     * DELETE /carts/me: Xóa (làm rỗng) toàn bộ giỏ hàng của người dùng hiện tại.
     */
    @DeleteMapping("/me")
    public ResponseEntity<Void> clearMyCart() {
        cartService.clearCart(HARDCODED_USER_ID);
        // 204 No Content (Xóa thành công nhưng không cần trả về nội dung)
        return ResponseEntity.noContent().build();
    }
}
