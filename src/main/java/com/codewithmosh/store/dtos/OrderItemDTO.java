package com.codewithmosh.store.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemDTO {
    // Dùng cho Request/Response
    private Long productId;
    private Integer quantity;

    // Dùng cho Response (Giá cố định tại thời điểm đặt hàng)
    private Double unitPrice;
    private Double subTotal;
    private String productName;
}
