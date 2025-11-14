package com.codewithmosh.store.services.impl;

import com.codewithmosh.store.dtos.AddToCartRequestDTO;
import com.codewithmosh.store.dtos.CartDTO;
import com.codewithmosh.store.dtos.CartItemDTO;
import com.codewithmosh.store.entities.Product; // Import Product Entity
import com.codewithmosh.store.entities.Cart; // Import Cart Entity
import com.codewithmosh.store.entities.CartItem; // Import CartItem Entity
import com.codewithmosh.store.repositories.CartItemRepository;
import com.codewithmosh.store.repositories.CartRepository;
import com.codewithmosh.store.repositories.ProductRepository; // Import Product Repository
import com.codewithmosh.store.services.CartService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository; // Dùng để lấy thông tin giá sản phẩm

    public CartServiceImpl(CartRepository cartRepository,
                           CartItemRepository cartItemRepository,
                           ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
    }

    // --- MAPPING UTILITIES ---

    /**
     * Ánh xạ CartItem Entity sang CartItemDTO
     * Giả định Product Entity có getPrice() và getName()
     */
    private CartItemDTO toItemDTO(CartItem item, Product product) {
        BigDecimal unitPrice = product.getPrice();
        BigDecimal totalPrice = unitPrice.multiply(BigDecimal.valueOf(item.getQuantity()));

        return new CartItemDTO(
                item.getProductId(),
                product.getName(),
                item.getQuantity(),
                unitPrice,
                totalPrice
        );
    }

    /**
     * Ánh xạ Cart Entity sang CartDTO
     */
    private CartDTO toCartDTO(Cart cart) {
        // Lấy tất cả Product IDs trong giỏ hàng
        List<Long> productIds = cart.getItems().stream()
                .map(CartItem::getProductId)
                .toList();

        // Tải tất cả Product cần thiết (Tối ưu hơn là gọi findById từng cái một)
        List<Product> products = productRepository.findAllById(productIds);
        var productMap = products.stream()
                .collect(Collectors.toMap(Product::getId, p -> p));

        BigDecimal cartTotal = BigDecimal.ZERO;

        List<CartItemDTO> itemDTOs = cart.getItems().stream()
                .filter(item -> productMap.containsKey(item.getProductId())) // Bỏ qua nếu sản phẩm không tồn tại
                .map(item -> {
                    Product product = productMap.get(item.getProductId());
                    CartItemDTO dto = toItemDTO(item, product);
                    cartTotal.add(dto.getTotalPrice());
                    return dto;
                })
                .toList();

        CartDTO dto = new CartDTO();
        dto.setId(cart.getId());
        dto.setUserId(cart.getUserId());
        dto.setCreatedAt(cart.getCreatedAt());
        dto.setItems(itemDTOs);
        dto.setCartTotal(cartTotal);

        return dto;
    }

    // --- SERVICE IMPLEMENTATION ---

    @Override
    public CartDTO getOrCreateCart(Long userId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUserId(userId);
                    return cartRepository.save(newCart);
                });
        return toCartDTO(cart);
    }

    @Override
    public CartDTO addItemToCart(Long userId, AddToCartRequestDTO requestDTO) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUserId(userId);
                    return cartRepository.save(newCart);
                });

        Product product = productRepository.findById(requestDTO.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found with ID: " + requestDTO.getProductId()));

        Optional<CartItem> existingItemOptional = cartItemRepository.findByCartIdAndProductId(cart.getId(), requestDTO.getProductId());

        if (existingItemOptional.isPresent()) {
            // Cập nhật số lượng (cộng dồn)
            CartItem existingItem = existingItemOptional.get();
            existingItem.setQuantity(existingItem.getQuantity() + requestDTO.getQuantity());
            cartItemRepository.save(existingItem);
        } else {
            // Thêm mới
            CartItem newItem = new CartItem();
            newItem.setCart(cart);
            newItem.setProductId(requestDTO.getProductId());
            newItem.setQuantity(requestDTO.getQuantity());
            cart.addCartItem(newItem); // Quan trọng: thiết lập mối quan hệ hai chiều
            cartItemRepository.save(newItem);
        }

        return toCartDTO(cart);
    }

    @Override
    public Optional<CartDTO> updateItemQuantity(Long userId, Long productId, int newQuantity) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Cart not found for user: " + userId));

        Optional<CartItem> existingItemOptional = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId);

        if (existingItemOptional.isEmpty()) {
            return Optional.empty(); // Không tìm thấy sản phẩm trong giỏ hàng
        }

        CartItem existingItem = existingItemOptional.get();

        if (newQuantity <= 0) {
            // Xóa sản phẩm nếu số lượng là 0 hoặc âm
            cart.removeCartItem(existingItem);
            cartItemRepository.delete(existingItem);
        } else {
            // Cập nhật số lượng
            existingItem.setQuantity(newQuantity);
            cartItemRepository.save(existingItem);
        }

        // Cần tải lại cart để đảm bảo DTO mới nhất
        return Optional.of(toCartDTO(cartRepository.findByUserId(userId).get()));
    }

    @Override
    public CartDTO removeItemFromCart(Long userId, Long productId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Cart not found for user: " + userId));

        Optional<CartItem> existingItemOptional = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId);

        if (existingItemOptional.isPresent()) {
            CartItem existingItem = existingItemOptional.get();
            cart.removeCartItem(existingItem);
            cartItemRepository.delete(existingItem);
        }

        // Tải lại giỏ hàng và trả về DTO mới
        return toCartDTO(cartRepository.findByUserId(userId).get());
    }

    @Override
    public void clearCart(Long userId) {
        Optional<Cart> cartOptional = cartRepository.findByUserId(userId);

        if (cartOptional.isPresent()) {
            Cart cart = cartOptional.get();
            // Xóa tất cả CartItem
            cart.getItems().clear();
            cartRepository.save(cart);
            // Do cascade type, các items sẽ bị xóa khỏi DB.
        }
    }
}
