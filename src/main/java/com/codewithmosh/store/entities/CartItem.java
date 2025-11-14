package com.codewithmosh.store.entities;
import com.codewithmosh.store.entities.Cart;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * Entity CartItem: Đại diện cho một sản phẩm và số lượng trong Giỏ hàng.
 */
@Entity
@Table(name = "cart_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Quan hệ ManyToOne với Cart (nhiều item thuộc về một giỏ hàng)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_id", nullable = false)
    private Cart cart;

    // TODO: Cần có Entity Product để thiết lập mối quan hệ này.
    // @ManyToOne(fetch = FetchType.LAZY)
    // @JoinColumn(name = "product_id", nullable = false)
    // private Product product;

    @Column(name = "product_id", nullable = false)
    private Long productId; // Tạm thời sử dụng ID cho đến khi Entity Product được tạo

    @Column(name = "quantity", nullable = false)
    private int quantity;
}
