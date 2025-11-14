package com.codewithmosh.store.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

/**
 * Entity Cart: Đại diện cho Giỏ hàng của một người dùng.
 * Quan hệ 1-1 với User (mỗi người dùng có một giỏ hàng).
 * Quan hệ 1-n với CartItem (một giỏ hàng chứa nhiều CartItem).
 */
@Entity
@Table(name = "carts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Cart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // TODO: Cần có Entity User để thiết lập mối quan hệ này.
    // Giả định mối quan hệ OneToOne giữa Cart và User.
    // Đây là trường khóa ngoại liên kết giỏ hàng với người dùng.
    // Tạm thời để trống hoặc sử dụng cột userId nếu User chưa được tạo.
    // @OneToOne(fetch = FetchType.LAZY)
    // @JoinColumn(name = "user_id", unique = true, nullable = false)
    // private User user;

    @Column(name = "user_id", unique = true, nullable = false)
    private Long userId; // Tạm thời sử dụng ID cho đến khi Entity User được tạo

    // Thời gian tạo Giỏ hàng
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    // Mối quan hệ OneToMany với CartItem
    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<CartItem> items = new HashSet<>();

    /**
     * Phương thức tiện ích để thêm CartItem vào giỏ hàng.
     */
    public void addCartItem(CartItem item) {
        this.items.add(item);
        item.setCart(this);
    }

    /**
     * Phương thức tiện ích để xóa CartItem khỏi giỏ hàng.
     */
    public void removeCartItem(CartItem item) {
        this.items.remove(item);
        item.setCart(null);
    }
}
