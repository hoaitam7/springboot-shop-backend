package com.codewithmosh.store.services;

import com.codewithmosh.store.dtos.OrderDTO;
import java.util.List;
import java.util.Optional;

public interface OrderService {

    // READ
    List<OrderDTO> findAllOrders();
    Optional<OrderDTO> findOrderDTOById(Long id);
    List<OrderDTO> findOrdersByUserId(Long userId);

    // CREATE
    // Giả định userId được lấy từ context bảo mật (ví dụ: JWT)
    OrderDTO createOrder(OrderDTO orderDTO, Long userId);

    // UPDATE (Chỉ cập nhật trạng thái)
    Optional<OrderDTO> updateOrderStatus(Long id, String status);

    // DELETE
    boolean deleteOrder(Long id);
}
