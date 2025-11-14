package com.codewithmosh.store.dtos;

import com.codewithmosh.store.entities.Order;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderDTO {
    private Long id;
    private String status;
    private LocalDateTime orderDate;
    private Double totalAmount;
    private Long userId;

    // Chi tiết các mặt hàng trong đơn
    private List<OrderItemDTO> items;
}
