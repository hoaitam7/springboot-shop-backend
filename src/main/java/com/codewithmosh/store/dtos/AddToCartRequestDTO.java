package com.codewithmosh.store.dtos;

import lombok.Getter;
import lombok.Setter;

/**
 * DTO dùng để nhận yêu cầu Thêm/Cập nhật sản phẩm vào giỏ hàng từ client.
 */
@Getter
@Setter
public class AddToCartRequestDTO {

    private Long productId;

    // Số lượng muốn thêm hoặc muốn set
    private int quantity;
}
